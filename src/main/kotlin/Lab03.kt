import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openrouter.OpenRouterModels
import ai.koog.prompt.executor.llms.all.simpleOpenRouterExecutor
import ai.koog.prompt.message.Message
import ai.koog.prompt.message.Message.Role
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val apiKey = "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"

    val executor = simpleOpenRouterExecutor(apiKey)

    // memória conversacional (histórico das mensagens)
    val conversationHistory = mutableListOf<Pair<Role, String>>()

    println("🧠 DeepSeek Conversational Agent iniciado! Digite 'sair' para encerrar.\n")

    while (true) {
        print("👤 Você: ")
        val userInput = readlnOrNull()?.trim().orEmpty()
        if (userInput.equals("sair", ignoreCase = true)) {
            println("👋 Encerrando conversa. Até logo!")
            break
        }

        // adiciona fala do usuário à memória
        conversationHistory += Role.User to userInput

        // cria o agente novo a cada turno
        val agent = AIAgent(
            promptExecutor = executor,
            agentConfig = AIAgentConfig(
                prompt = prompt("chat") {
                    system(
                        """
                        Você é um assistente educado e especializado em matemática, ciência e cultura geral.
                        Seja direto, preciso e claro em suas respostas.
                        Mantenha contexto das conversas anteriores.
                        """.trimIndent()
                    )

                    // inclui histórico anterior no prompt
                    conversationHistory.forEach { (role, message) ->
                        when (role) {
                            Role.User -> user(message)
                            Role.Assistant -> assistant(message)
                            else -> {}
                        }
                    }
                },
                model = OpenRouterModels.Claude3Haiku,
                maxAgentIterations = 3
            ),
            installFeatures = {
                install(EventHandler) {
                    onAgentCompleted { ctx ->
                        val response = ctx.result.toString()
                        println("\n💬 Resposta:\n$response\n")
                        conversationHistory += Role.Assistant to response
                    }
                }
            }
        )

        // executa uma rodada de conversa
        agent.run(userInput)
    }
}