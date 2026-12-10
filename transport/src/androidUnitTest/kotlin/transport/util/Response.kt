package transport.util

import com.genesys.cloud.messenger.transport.core.ErrorMessage
import com.genesys.cloud.messenger.transport.core.Message
import com.genesys.cloud.messenger.transport.util.SIGNED_IN
import com.genesys.cloud.messenger.transport.utility.AttachmentValues
import com.genesys.cloud.messenger.transport.utility.ErrorTest
import com.genesys.cloud.messenger.transport.utility.ListPickerTestValues
import com.genesys.cloud.messenger.transport.utility.TestValues
import com.genesys.cloud.messenger.transport.utility.TimeSlotPickerTestValues
import kotlinx.serialization.json.Json

internal object Response {
    fun configureSuccess(
        connected: Boolean = true,
        readOnly: Boolean = false,
        maxCustomDataBytes: Int = TestValues.MAX_CUSTOM_DATA_BYTES,
        allowedMedia: String = AllowedMedia.empty,
        blockedExtensions: String = AllowedMedia.emptyBlockedExtensions,
        clearedExistingSession: Boolean = false,
        durationSeconds: Long? = null,
        expirationDate: Long? = null,
    ): String {
        val sessionDuration =
            listOfNotNull(
                durationSeconds?.let { ""","durationSeconds":$it""" },
                expirationDate?.let { ""","expirationDate":$it""" },
            ).joinToString("")
        return """{"type":"response","class":"SessionResponse","code":200,"body":{"connected":$connected,"newSession":true,"readOnly":$readOnly,"maxCustomDataBytes":$maxCustomDataBytes$allowedMedia$blockedExtensions,"clearedExistingSession":$clearedExistingSession$sessionDuration}}"""
    }

    const val configureSuccessWithNewSessionFalse =
        """{"type":"response","class":"SessionResponse","code":200,"body":{"connected":true,"newSession":false}}"""
    const val webSocketRequestFailed =
        """{"type":"response","class":"string","code":400,"body":"Request failed."}"""
    const val clientError403Normal =
        """{"type":"response","class":"string","code":403,"body":"HTTP authorization error"}"""
    const val clientError403SessionAuthFailed =
        """{"type":"response","class":"string","code":403,"body":"${ErrorMessage.SessionAuthFailed}"}"""
    const val clientError403TryAuthenticateAgain =
        """{"type":"response","class":"string","code":403,"body":"${ErrorMessage.TryAuthenticateAgain}"}"""
    const val defaultStructuredEvents = """${StructuredEvent.typingOff},${StructuredEvent.typingOn}"""

    fun onMessage(direction: Message.Direction = Message.Direction.Inbound) = """{"type":"message","class":"StructuredMessage","code":200,"body":{"text":"Hello world!","direction":"${direction.name}","id":"test_id","channel":{"time":"2022-08-22T19:24:26.704Z","messageId":"message_id"},"type":"Text"},"tracingId":"some_custom_message_id"}"""

    fun onMessageWithAttachment(direction: Message.Direction = Message.Direction.Outbound) = """{"type":"message","class":"StructuredMessage","code":200,"body":{"direction":"${direction.name}","id":"msg_id","channel":{"time":"some_time","type":"Private"},"type":"Text","text":"Hi","content":[{"attachment":{"id":"attachment_id","filename":"image.png","mediaType":"Image","fileSize":${AttachmentValues.FILE_SIZE},"mime":"image/png","url":"https://downloadurl.com"},"contentType":"Attachment"}],"originatingEntity":"Human"}}"""

    const val onMessageWithQuickReplies =
        """{"type":"message","class":"StructuredMessage","code":200,"body":{"direction":"Outbound","id":"msg_id","channel":{"time":"some_time","type":"Private"},"type":"Structured","text":"Hi","content":[{"contentType":"QuickReply","quickReply":{"text":"text_a","payload":"payload_a","action":"action_a"}},{"contentType":"QuickReply","quickReply":{"text":"text_b","payload":"payload_b","action":"action_b"}}],"originatingEntity":"Bot"}}"""
    const val onMessageWithoutQuickReplies =
        """{"type":"message","class":"StructuredMessage","code":200,"body":{"direction":"Outbound","id":"msg_id","channel":{"time":"some_time","type":"Private"},"type":"Structured","text":"Hi","originatingEntity":"Bot"}}"""

    const val onMessageWithDatePickerStructured =
        """{"type":"message","class":"StructuredMessage","code":200,"body":{"direction":"Outbound","id":"msg_id","originatingMessageId":"msg_id","channel":{"time":"some_time","type":"Private"},"type":"Structured","text":"Pick a time","content":[{"contentType":"DatePicker","datePicker":{"title":"${TimeSlotPickerTestValues.TITLE}","subtitle":"${TimeSlotPickerTestValues.SUBTITLE}","imageUrl":"${TimeSlotPickerTestValues.IMAGE_URL}","availableTimes":[{"duration":${TimeSlotPickerTestValues.DURATION},"dateTime":"${TimeSlotPickerTestValues.DATE_TIME_ISO}"}]}}],"originatingEntity":"Bot"}}"""
    const val attachmentDeleted =
        """{"type":"message","class":"AttachmentDeletedResponse","code":200,"body":{"attachmentId":"attachment_id"}}"""
    const val typingIndicatorForbidden =
        """{"type":"response","class":"string","code":403,"body":"Turn on the Feature Toggle or fix the configuration."}"""
    const val sessionNotFound =
        """{"type": "response","class": "string","code": 4007,"body": "session not found error message"}"""
    const val sessionExpired =
        """{"type": "response","class": "string","code": 4006,"body": "session expired error message"}"""
    const val cannotDowngradeToUnauthenticated =
        """{"type": "response","class": "string","code": 4017,"body": "${ErrorTest.MESSAGE}"}"""
    const val sessionExpiredEvent =
        """{"type": "response","class": "SessionExpiredEvent","code": 200,"body": {}}"""
    const val messageTooLong =
        """{"type": "response","class": "string","code": 4011,"body": "message too long"}"""
    const val tooManyRequests =
        """{"type":"response","class":"TooManyRequestsErrorMessage","code":429,"body":{"retryAfter":3,"errorCode":4029,"errorMessage":"Message rate too high for this session"}}"""
    const val customAttributeSizeTooLarge =
        """{"type":"response","class":"string","code":4013,"body":"Custom Attributes in channel metadata is larger than 2048 bytes"}"""
    const val connectionClosedEventNoReason =
        """{"type":"message","class":"ConnectionClosedEvent","code":200,"body":{}}"""
    const val connectionClosedEventReasonSignIn =
        """{"type":"message","class":"ConnectionClosedEvent","code":200,"body":{"reason":"$SIGNED_IN"}}"""
    const val logoutEvent =
        """{"type":"message","class":"LogoutEvent","code":200,"body":{}}"""
    const val unauthorized =
        """{"type": "response","class": "string","code": 401,"body": "User is unauthorized"}"""
    const val sessionClearedEvent =
        """{"type":"message","class":"SessionClearedEvent","code":200,"body":{}}"""
    const val echo =
        """{"type":"response","class":"StructuredMessage","code":200,"body":{"text":"ping","type":"Text","direction":"Inbound","id":"echo_id"}, "tracingId":"SGVhbHRoQ2hlY2tNZXNzYWdlSWQ=" }"""
    const val unknownErrorEvent =
        """{"type":"response","class":"string","code":5000,"body":"Request failed."}"""
    const val uploadSuccessEvent =
        """{"type":"message","class":"UploadSuccessEvent","code":200,"body":{"attachmentId":"test_attachment_id","downloadUrl":"https://downloadurl.png","timestamp":"2022-08-22T19:24:26.704Z"}}"""
    const val presignedUrlResponse =
        """{"type":"response","class":"PresignedUrlResponse","code":200,"body":{"attachmentId":"test_attachment_id","headers":{"x-amz-tagging":"abc"},"url":"https://downloadurl.png"}}"""
    const val generateUrlError =
        """{"type":"message","class":"GenerateUrlError","code":200,"body":{"attachmentId":"test_attachment_id","errorCode":4001,"errorMessage":"This is a generic error message for testing."}}"""
    const val uploadFailureEvent =
        """{"type":"message","class":"UploadFailureEvent","code":200,"body":{"attachmentId":"test_attachment_id","errorCode":4001,"errorMessage":"This is a generic error message for testing.","timestamp":"2022-08-22T19:24:26.704Z"}}"""
    const val healthCheckResponse =
        """{"type":"response","class":"StructuredMessage","code":200,"body":{"text":"ping","type":"Text","direction":"Inbound","id":"echo_id"},"tracingId":"SGVhbHRoQ2hlY2tNZXNzYWdlSWQ="}"""

    fun healthCheckResponseWithSessionDuration(
        durationSeconds: Long? = null,
        expirationDate: Long? = null
    ): String {
        val metadataEntries = mutableListOf<String>()
        if (durationSeconds != null) {
            metadataEntries.add(""""durationSeconds":"$durationSeconds"""")
        }
        if (expirationDate != null) {
            metadataEntries.add(""""expirationDate":"$expirationDate"""")
        }
        val metadataJson =
            if (metadataEntries.isNotEmpty()) {
                """"metadata":{${metadataEntries.joinToString(",")}}"""
            } else {
                ""
            }
        val bodyContent =
            listOfNotNull(
                """"text":"ping"""",
                """"type":"Text"""",
                """"direction":"Inbound"""",
                """"id":"echo_id"""",
                metadataJson.takeIf { it.isNotEmpty() }
            ).joinToString(",")
        return """{"type":"response","class":"StructuredMessage","code":200,"body":{$bodyContent},"tracingId":"SGVhbHRoQ2hlY2tNZXNzYWdlSWQ="}"""
    }

    const val jwtResponse =
        """{"type":"response","class":"JwtResponse","code":200,"body":{"jwt":"some_jwt","exp":333}}"""

    fun clearConversationForbidden(errorMessage: String = "Presence events Conversation Clear are not supported") = """{"type":"response","class":"string","code":403,"body":"$errorMessage"}"""

    const val onMessageWithPostbackCardReply =
        """{"type":"message","class":"StructuredMessage","code":200,"body":{"direction":"Outbound","id":"msg_id","channel":{"time":"some_time","type":"Private"},"type":"Structured","text":"You selected this card option","content":[{"contentType":"Card","card":{"title":"Title","description":"Description","image":"http://image.com/image.png","actions":[{"type":"Postback","text":"Select this option","payload":"postback_payload"}]}}],"originatingEntity":"Bot"}}"""

    // Note: includes the extra "replyMessage":{} field emitted by the backend to exercise ignoreUnknownKeys.
    const val onMessageWithListPicker =
        """{"type":"message","class":"StructuredMessage","code":200,"body":{"direction":"Outbound","id":"msg_id","channel":{"time":"some_time","type":"Private"},"type":"Structured","text":"Pick from the list","content":[{"contentType":"ListPicker","listPicker":{"sections":[{"title":"${ListPickerTestValues.SECTION_TITLE}","multipleSelection":true,"items":[{"id":"${ListPickerTestValues.ITEM_ID}","title":"${ListPickerTestValues.ITEM_TITLE}","subtitle":"${ListPickerTestValues.ITEM_SUBTITLE}","imageUrl":"${ListPickerTestValues.ITEM_IMAGE_URL}"}]}],"replyMessage":{},"receivedMessage":{"title":"${ListPickerTestValues.HEADER_TITLE}","subtitle":"${ListPickerTestValues.HEADER_SUBTITLE}","imageUrl":"${ListPickerTestValues.HEADER_IMAGE_URL}"}}}],"originatingEntity":"Bot"}}"""

    fun structuredMessageWithEvents(
        events: String = defaultStructuredEvents,
        direction: Message.Direction = Message.Direction.Outbound,
        metadata: Map<String, String> = mapOf("correlationId" to "0000000-0000-0000-0000-0000000000"),
    ): String {
        return """{"type": "message","class": "StructuredMessage","code": 200,"body": {"direction": "${direction.name}","id": "0000000-0000-0000-0000-0000000000","channel": {"time": "2022-03-09T13:35:31.104Z","messageId": "0000000-0000-0000-0000-0000000000"},"type": "Event","metadata": ${
            Json.encodeToString(metadata)
        },"events": [$events]}}"""
    }

    fun presignedUrlResponse(
        attachmentId: String = "88888888-8888-8888-8888-888888888888",
        headers: String = "",
        url: String = "https://downloadUrl.com",
        fileSize: Int = 1,
        fileName: String = "test_asset.png",
        fileType: String = "image/jpeg",
    ): String {
        return """{"type":"response","class":"PresignedUrlResponse","code":200,"body":{"attachmentId":"$attachmentId","headers":{$headers},"url":"$url","fileName":"$fileName","fileSize":$fileSize,"fileType":"$fileType"}}"""
    }

    internal object AllowedMedia {
        const val empty = ""
        const val emptyBlockedExtensions = ""
        const val listOfBlockedExtensions = ""","blockedExtensions":[".ade",".adp"]"""
        const val noInbound = ""","allowedMedia":{}"""
        const val emptyInbound = ""","allowedMedia":{"inbound":{}}"""
        const val listOfFileTypesWithMaxSize = ""","allowedMedia":{"inbound":{"fileTypes":[{"type":"video/mpg"},{"type":"video/3gpp"}],"maxFileSizeKB":10240}}"""
        const val listOfFileTypesWithWildcardAndMaxSize = ""","allowedMedia":{"inbound":{"fileTypes":[{"type":"*/*"},{"type":"video/3gpp"}],"maxFileSizeKB":10240}}"""
    }

    object StructuredEvent {
        const val presenceJoin = """{"eventType":"Presence","presence":{"type":"Join"}}"""
        const val presenceDisconnect = """{"eventType":"Presence","presence":{"type":"Disconnect"}}"""
        const val presenceSignIn = """{"eventType":"Presence","presence":{"type":"SignIn"}}"""
        const val typingOn = """{"eventType": "Typing","typing": {"type": "On","duration": 5000}}"""
        const val typingOff = """{"eventType": "Typing","typing": {"type": "Off","duration": 1000}}"""
        const val unknown = """{"eventType":"Fake","bloop":{"bip":"bop"}}"""
    }
}
