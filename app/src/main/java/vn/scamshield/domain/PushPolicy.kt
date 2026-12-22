package vn.scamshield.domain

object PushPolicy {
    private val event = Regex("[a-zA-Z0-9]{20}")
    fun accept(data: Map<String, String>, device: String?, lastIds: Set<String>): Boolean =
        device != null && data.keys == setOf("kind", "device", "event") &&
            data["kind"] == "family" && data["device"] == device &&
            data.getValue("event").matches(event) && data["event"] !in lastIds

    fun active(recipient: String, sender: String, link: String, members: List<*>, state: String?,
               linkedAt: Long, sentAt: Long): Boolean =
        recipient != sender && state == "active" && members.size == 2 &&
            members.contains(recipient) && members.contains(sender) && link == members.joinToString("~") &&
            linkedAt in 1..sentAt
}
