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
                model = OpenRouterModels.DeepSeekV30324,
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