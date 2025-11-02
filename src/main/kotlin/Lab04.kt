import agent.AgentFactory
import memory.MemoryManager

fun main() {
    val apiKey = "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"

    val memory = MemoryManager(maxRecentMessages = 2)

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
