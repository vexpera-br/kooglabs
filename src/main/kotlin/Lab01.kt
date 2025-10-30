import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.dsl.extension.onAssistantMessage
import ai.koog.prompt.executor.llms.all.simpleOpenRouterExecutor
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openrouter.OpenRouterModels
import ai.koog.agents.features.eventHandler.feature.EventHandler
import kotlinx.coroutines.runBlocking

// Defina sua estratégia customizada
val myStrategy = strategy<String, String>("fibonacci‑reasoning") {
    // Etapa 1: pensar
    val think by nodeLLMRequest("think")

    // Etapa 2: responder baseado no pensamento
    val answer by nodeLLMRequest("answer")

    // Conexões
    edge(nodeStart forwardTo think)
    edge(think forwardTo answer onAssistantMessage { true })
    edge(answer forwardTo nodeFinish onAssistantMessage { true })
}

fun main() = runBlocking {
    val apiKey = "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"
    val executor = simpleOpenRouterExecutor(apiKey)

    val reasoningLog = mutableListOf<String>()
    var finalAnswer: String? = null

    val agent = AIAgent(
        promptExecutor = executor,
        strategy = myStrategy,
        agentConfig = AIAgentConfig(
            prompt = prompt("chat") {
                system(
                    """
                    Você é um agente de raciocínio passo a passo.  
                    Primeiro gere seu pensamento (“Thought:”),  
                    depois gere a resposta (“Answer:”).
                    """.trimIndent()
                )
            },
            model = OpenRouterModels.DeepSeekV30324,
            maxAgentIterations = 7
        ),
        installFeatures = {
            install(EventHandler) {
                onNodeExecutionCompleted { ctx ->
                    reasoningLog += "${ctx.node.name}: ${ctx.output}"
                }
                onAgentCompleted { ctx ->
                    finalAnswer = ctx.result.toString()
                }
            }
        }
    )

    agent.run("Me explique a sequência de Fibonacci.")

    println("\n=== Log de passos ===")
    reasoningLog.forEachIndexed { i, s -> println("Passo ${i+1}: $s") }
    println("\n✅ Resposta final: $finalAnswer")
}
