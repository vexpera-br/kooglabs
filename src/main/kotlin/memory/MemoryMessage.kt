// === memory/MemoryMessage.kt ===

package memory

sealed class MemoryMessage(open val content: String, val role: String) {
    data class User(override val content: String) : MemoryMessage(content, "user")
    data class Assistant(override val content: String) : MemoryMessage(content, "assistant")
    data class System(override val content: String) : MemoryMessage(content, "system")
}
