import agent.AgentFactory
import memory.MemoryManager

fun main() {
    val apiKey = KeyStore.OpenRouter

    val memory = MemoryManager(maxRecentMessages = 2, apiKey = apiKey)

    val chat = ConversationalAgent(
        memory = memory,
        agentFactory = { key, mem ->
            AgentFactory.createConversationalAgent(
                apiKey = key,
                memoryManager = mem,
                maxIterations = 4
            )
        },
        apiKey = apiKey
    )

    chat.start()
}
