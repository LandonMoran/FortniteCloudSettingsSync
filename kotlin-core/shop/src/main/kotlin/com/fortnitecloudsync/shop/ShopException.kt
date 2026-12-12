package com.fortnitecloudsync.shop

// One failure of the item shop, with a sentence a screen reader can say as it
// is. The status and the service code stay for the log.
class ShopException(
    val status: Int?,
    val errorCode: String?,
    val speakable: String
) : Exception(speakable) {

    companion object {
        private val codePattern = Regex("\"errorCode\"\\s*:\\s*\"([^\"]+)\"")

        fun fromResponse(operation: String, status: Int, body: String): ShopException {
            val code = codePattern.find(body)?.groupValues?.get(1)
            return ShopException(status, code, sentenceFor(operation, status, code))
        }

        fun fromMessage(status: Int?, speakable: String): ShopException =
            ShopException(status, null, speakable)

        /**
         * The four things that go wrong on a buy or a refund, in plain words,
         * then the plain sentences for a refused call.
         */
        fun sentenceFor(operation: String, status: Int, errorCode: String?): String {
            val code = errorCode.orEmpty().lowercase()

            if (code.contains("already_refunded") || code.contains("already refunded")) {
                return "That purchase is already refunded."
            }
            if (code.contains("already_owned") || code.contains("already owned")) {
                return "You already own that item."
            }
            if (code.contains("insufficient") || code.contains("not_enough") || code.contains("not enough")) {
                return "You do not have enough V-Bucks for that."
            }
            if (code.contains("not_refundable") || code.contains("refund_not_allowed")) {
                return "That item cannot be refunded."
            }
            if (code.contains("refund") &&
                (code.contains("not_allowed") || code.contains("ineligible") || code.contains("undo_timeout"))
            ) {
                return "That item cannot be refunded."
            }
            if (
                code.contains("not_in_catalog") || code.contains("not_available") ||
                code.contains("notavailable") || code.contains("catalog_out_of_date") ||
                code.contains("catalogentry_not_found") || code.contains("offer_not_found") ||
                code.contains("no longer")
            ) {
                return "That offer is no longer in the item shop."
            }

            return when (status) {
                400 -> "Epic did not accept $operation. Try again."
                401, 403 -> "Epic refused $operation. Please sign in again."
                404 -> "Epic could not find what $operation needed."
                409 -> "Epic was still working on the last change for $operation. Try again."
                429 -> "Epic is busy with $operation. Wait a moment and try again."
                in 500..599 -> "Epic had a problem with $operation. Try again in a moment."
                else -> "Epic refused $operation. It sent code $status."
            }
        }
    }
}
