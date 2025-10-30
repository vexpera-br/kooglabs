// === memory/MemoryManager.kt ===

package memory

/**
 * Gerencia a memória conversacional, aplicando janelas, resumos e compressão.
 */
class MemoryManager(
    private val store: MemoryStore = InMemoryStore(),
    private val compressor: MemoryCompressor = SimpleSummarizer(),
    private val maxRecentMessages: Int = 6
) {
    fun addMessage(message: MemoryMessage) = store.add(message)

    fun getAll(): List<MemoryMessage> = store.getAll()

    fun buildContext(): List<MemoryMessage> {
        val all = store.getAll()
        if (all.size <= maxRecentMessages) return all

        // Divide: bloco antigo resumido + últimos N
        val older = all.dropLast(maxRecentMessages)
        val recent = all.takeLast(maxRecentMessages)
        val summary = compressor.compress(older)
        return listOf(summary) + recent
    }
}
