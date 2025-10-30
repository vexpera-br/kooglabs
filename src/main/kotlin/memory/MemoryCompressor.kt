// === memory/MemoryCompressor.kt ===

package memory

/**
 * Stub de compressor — futuramente usará LLM para resumir blocos antigos.
 */
interface MemoryCompressor {
    fun compress(messages: List<MemoryMessage>): MemoryMessage.System
}

class SimpleSummarizer : MemoryCompressor {
    override fun compress(messages: List<MemoryMessage>): MemoryMessage.System {
        val joined = messages.joinToString(" | ") { "[${it.role}] ${it.content}" }
        val summary = "Resumo parcial: ${joined.take(500)}..."
        return MemoryMessage.System(summary)
    }
}
