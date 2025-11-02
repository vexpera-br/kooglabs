package memory

class MemoryManager(
    private val apiKey: String,
    private val maxRecentMessages: Int = 6
) {
    private val recentMessages = mutableListOf<MemoryMessage>()
    private val vectorStore = VectorMemoryStore(apiKey)
    private val compressor = MemoryCompressor(apiKey)

    fun addMessage(msg: MemoryMessage) {
        recentMessages.add(msg)
        if (msg is MemoryMessage.Assistant || msg is MemoryMessage.User) {
            runCatching { kotlinx.coroutines.runBlocking { vectorStore.add(msg.content) } }
        }

        if (recentMessages.size > maxRecentMessages) {
            val toCompress = recentMessages.dropLast(maxRecentMessages / 2)
            runCatching {
                val summary = kotlinx.coroutines.runBlocking { compressor.compress(toCompress) }
                recentMessages.clear()
                recentMessages += MemoryMessage.System("Resumo de contexto: $summary")
            }
        }
    }

    fun buildContext(query: String): List<MemoryMessage> {
        val similar = runCatching {
            vectorStore.search(query)
        }.getOrDefault(emptyList())

        return recentMessages + similar.map { MemoryMessage.System("Relembrado: $it") }
    }
}
