package transport.core.messagingclient

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.genesys.cloud.messenger.transport.core.MessagingClient
import com.genesys.cloud.messenger.transport.core.StateMachine
import com.genesys.cloud.messenger.transport.core.events.Event
import com.genesys.cloud.messenger.transport.core.events.HEALTH_CHECK_COOL_DOWN_MILLISECONDS
import com.genesys.cloud.messenger.transport.core.isReadOnly
import com.genesys.cloud.messenger.transport.util.Platform
import com.genesys.cloud.messenger.transport.util.logs.LogMessages
import com.genesys.cloud.messenger.transport.utility.TestValues
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifySequence
import org.junit.Test
import transport.util.Request
import transport.util.Response
import transport.util.fromClosedToConnecting
import transport.util.fromConnectedToConfigured
import transport.util.fromConnectingToConnected
import kotlin.test.assertFailsWith

class MessagingClientHealthCheckTest : BaseMessagingClientTest() {
    @Test
    fun `when send HealthCheck`() {
        every { mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) }) } answers {
            slot.captured.onMessage(Response.echo)
        }
        subject.connect()

        subject.sendHealthCheck()

        verifySequence {
            connectSequence()
            mockLogger.d(capture(logSlot))
            mockLogger.d(capture(logSlot))
            mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) })
            mockSessionDurationHandler.updateSessionDuration(null, null)
            mockEventHandler.onEvent(Event.HealthChecked)
        }
        verify(exactly = 0) {
            mockMessageStore.update(any())
            mockCustomAttributesStore.onSent()
            mockAttachmentHandler.onSent(any())
            userTypingProvider.clear()
        }
    }

    @Test
    fun `when send HealthCheck twice without cool down`() {
        subject.connect()

        subject.sendHealthCheck()
        subject.sendHealthCheck()

        verify(exactly = 1) { mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) }) }
    }

    @Test
    fun `when send HealthCheck twice with cool down`() {
        val healthCheckCoolDownInMilliseconds = HEALTH_CHECK_COOL_DOWN_MILLISECONDS + 250

        subject.connect()

        subject.sendHealthCheck()
        // Fast forward epochMillis by healthCheckCoolDownInMilliseconds.
        every { mockTimestampFunction.invoke() } answers { Platform().epochMillis() + healthCheckCoolDownInMilliseconds }
        subject.sendHealthCheck()

        verify(exactly = 2) { mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) }) }
    }

    @Test
    fun `when connect send HealthCheck reconnect and send HealthCheck again without delay`() {
        subject.connect()
        subject.sendHealthCheck()
        subject.disconnect()
        subject.connect()
        subject.sendHealthCheck()

        verifySequence {
            connectSequence()
            mockLogger.d(capture(logSlot))
            mockLogger.d(capture(logSlot))
            mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) })
            disconnectSequence()
            mockLogger.i(capture(logSlot))
            mockStateChangedListener(fromClosedToConnecting)
            mockPlatformSocket.openSocket(any())
            mockStateChangedListener(fromConnectingToConnected)
            mockLogger.d(capture(logSlot))
            mockPlatformSocket.sendMessage(match { Request.isConfigureRequest(it) })
            mockVault.wasAuthenticated = false
            mockAttachmentHandler.fileAttachmentProfile = any()
            mockReconnectionHandler.clear()
            mockJwtHandler.clear()
            mockCustomAttributesStore.maxCustomDataBytes = TestValues.MAX_CUSTOM_DATA_BYTES
            mockSessionDurationHandler.updateSessionDuration(any(), any())
            mockStateChangedListener(fromConnectedToConfigured)
            mockLogger.d(capture(logSlot))
            mockLogger.d(capture(logSlot))
            mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) })
        }
        assertThat(logSlot[0].invoke()).isEqualTo(LogMessages.CONNECT)
        assertThat(logSlot[1].invoke()).isEqualTo(LogMessages.configureSession(Request.token, false))
        assertThat(logSlot[2].invoke()).isEqualTo(LogMessages.SEND_HEALTH_CHECK)
        assertThat(logSlot[3].invoke()).isEqualTo(LogMessages.WILL_SEND_MESSAGE)
        assertThat(logSlot[4].invoke()).isEqualTo(LogMessages.DISCONNECT)
        assertThat(logSlot[5].invoke()).isEqualTo(LogMessages.CLEAR_CONVERSATION_HISTORY)
        assertThat(logSlot[6].invoke()).isEqualTo(LogMessages.CONNECT)
        assertThat(logSlot[7].invoke()).isEqualTo(LogMessages.configureSession(Request.token, false))
        assertThat(logSlot[8].invoke()).isEqualTo(LogMessages.SEND_HEALTH_CHECK)
        assertThat(logSlot[9].invoke()).isEqualTo(LogMessages.WILL_SEND_MESSAGE)
    }

    @Test
    fun `when not connected and send HealthCheck`() {
        assertFailsWith<IllegalStateException> {
            subject.sendHealthCheck()
        }
    }

    @Test
    fun `when SocketListener invoke onMessage with HealthCheck response message`() {
        subject.connect()

        slot.captured.onMessage(Response.echo)

        verifySequence {
            connectSequence()
            mockSessionDurationHandler.updateSessionDuration(null, null)
            mockEventHandler.onEvent(Event.HealthChecked)
        }
    }

    @Test
    fun `when SocketListener invoke onMessage with HealthCheck response containing durationSeconds and expirationDate`() {
        val givenDurationSeconds = 3600L
        val givenExpirationDate = 1700000000L
        subject.connect()

        slot.captured.onMessage(Response.healthCheckResponseWithSessionDuration(givenDurationSeconds, givenExpirationDate))

        verifySequence {
            connectSequence()
            mockSessionDurationHandler.updateSessionDuration(givenDurationSeconds, givenExpirationDate)
            mockEventHandler.onEvent(Event.HealthChecked)
        }
    }

    @Test
    fun `when SocketListener invoke onMessage with HealthCheck response containing only durationSeconds`() {
        val givenDurationSeconds = 7200L
        subject.connect()

        slot.captured.onMessage(Response.healthCheckResponseWithSessionDuration(durationSeconds = givenDurationSeconds))

        verifySequence {
            connectSequence()
            mockSessionDurationHandler.updateSessionDuration(givenDurationSeconds, null)
            mockEventHandler.onEvent(Event.HealthChecked)
        }
    }

    @Test
    fun `when SocketListener invoke onMessage with HealthCheck response containing only expirationDate`() {
        val givenExpirationDate = 1700000000L
        subject.connect()

        slot.captured.onMessage(Response.healthCheckResponseWithSessionDuration(expirationDate = givenExpirationDate))

        verifySequence {
            connectSequence()
            mockSessionDurationHandler.updateSessionDuration(null, givenExpirationDate)
            mockEventHandler.onEvent(Event.HealthChecked)
        }
    }

    @Test
    fun `when SocketListener invoke onMessage with HealthCheck response in ReadOnly state`() {
        val givenDurationSeconds = 3600L
        val givenExpirationDate = 1700000000L
        subject.connect()
        slot.captured.onMessage(
            Response.structuredMessageWithEvents(
                events = Response.StructuredEvent.presenceDisconnect,
                metadata = mapOf("readOnly" to "true")
            )
        )

        slot.captured.onMessage(Response.healthCheckResponseWithSessionDuration(givenDurationSeconds, givenExpirationDate))

        assertThat(subject.currentState).isReadOnly()
        verify { mockEventHandler.onEvent(Event.HealthChecked) }
        verify(exactly = 0) {
            mockSessionDurationHandler.updateSessionDuration(givenDurationSeconds, any())
            mockSessionDurationHandler.updateSessionDuration(any(), givenExpirationDate)
        }
    }

    @Test
    fun `when session duration triggers health check after Presence Disconnect with readOnly`() {
        subject.connect()
        slot.captured.onMessage(
            Response.structuredMessageWithEvents(
                events = Response.StructuredEvent.presenceDisconnect,
                metadata = mapOf("readOnly" to "true")
            )
        )

        triggerSessionDurationHealthCheck()

        assertThat(subject.currentState).isReadOnly()
        verifyHealthCheckSkipped()
    }

    @Test
    fun `when session duration triggers health check and configured session is ReadOnly`() {
        every { mockPlatformSocket.sendMessage(match { Request.isConfigureRequest(it) }) } answers {
            slot.captured.onMessage(Response.configureSuccess(readOnly = true))
        }
        subject.connect()

        triggerSessionDurationHealthCheck()

        assertThat(subject.currentState).isReadOnly()
        verifyHealthCheckSkipped()
    }

    @Test
    fun `when session duration triggers health check and client is Configured`() {
        subject.connect()

        triggerSessionDurationHealthCheck()

        verify { mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) }) }
        verify(exactly = 0) { mockLogger.w(match { it() == LogMessages.HEALTH_CHECK_SKIPPED_INVALID_STATE }) }
    }

    @Test
    fun `when session duration triggers health check but state changes before it is sent`() {
        val mockStateMachine: StateMachine =
            mockk(relaxed = true) {
                every { currentState } returnsMany
                    listOf(
                        MessagingClient.State.Configured(connected = true, newSession = true),
                        MessagingClient.State.ReadOnly,
                    )
            }
        buildSubject(stateMachine = mockStateMachine)

        triggerSessionDurationHealthCheck()

        verifyHealthCheckSkipped()
    }

    /** Runs the health check callback the newest client registered on the session duration handler. */
    private fun triggerSessionDurationHealthCheck() {
        val triggers = mutableListOf<() -> Unit>()
        verify { mockSessionDurationHandler.setTriggerHealthCheck(capture(triggers)) }
        triggers.last().invoke()
    }

    private fun verifyHealthCheckSkipped() {
        verify(exactly = 0) { mockPlatformSocket.sendMessage(match { Request.isEchoRequest(it) }) }
        verify { mockLogger.w(capture(logSlot)) }
        assertThat(logSlot.last().invoke()).isEqualTo(LogMessages.HEALTH_CHECK_SKIPPED_INVALID_STATE)
    }
}
