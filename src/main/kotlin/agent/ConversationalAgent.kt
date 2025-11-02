import ai.koog.agents.core.agent.AIAgent
import kotlinx.coroutines.runBlocking
import memory.MemoryManager
import memory.MemoryMessage

class ConversationalAgent(
    private val memory: MemoryManager,
    private val agentFactory: (String, MemoryManager) -> AIAgent<String, String>,
    private val apiKey: String
) {
    fun start() = runBlocking {
        println("🧠 Conversational Agent iniciado! Digite 'sair' para encerrar.\n")

        while (true) {
            print("👤 Você: ")
            val userInput = readlnOrNull()?.trim().orEmpty()
            if (userInput.equals("sair", ignoreCase = true)) break

            memory.addMessage(MemoryMessage.User(userInput))

            val context = memory.buildContext()
            val combinedPrompt = buildString {
                context.forEach { msg -> appendLine("[${msg.role}] ${msg.content}") }
                appendLine()
                append("Pergunta atual: ")
                append(userInput)
            }

            // 🔑 cria um NOVO agente para este turno
            val agent = agentFactory(apiKey, memory)
            val response = agent.run(combinedPrompt)

            println("\n💬 Resposta:\n$response\n")
            memory.addMessage(MemoryMessage.Assistant(response.toString()))
        }
    }
}
