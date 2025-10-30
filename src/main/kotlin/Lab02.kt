import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.dsl.extension.onAssistantMessage
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openrouter.OpenRouterModels
import ai.koog.prompt.executor.llms.all.simpleOpenRouterExecutor
import ai.koog.prompt.message.Message
import ai.koog.prompt.message.ResponseMetaInfo
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val apiKey = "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"

    val executor = simpleOpenRouterExecutor(apiKey)
    val result = ReasoningResult()

    val strat = strategy<String, String>("real-reasoning-chain") {
        // 1️⃣ Passo de raciocínio
        val think by nodeLLMRequest("think")

        // 2️⃣ Passo de resposta (concatena e devolve Message.Response)
        val answer by node<Message.Response, Message.Response>("answer") { thoughtResp ->
            val thoughtText = thoughtResp.content.orEmpty()
            val finalPrompt = prompt("chat") {
                system(
                    """
                    Você é um matemático didático.
                    Use o raciocínio a seguir para formular uma resposta final clara, em primeira pessoa e objetiva.
                    """.trimIndent()
                )
                user(thoughtText)
            }

            val responses = executor.execute(
                prompt = finalPrompt,
                model = OpenRouterModels.DeepSeekV30324
            )
            val fullContent = responses.joinToString("\n") { it.content.orEmpty() }.ifBlank { "(sem conteúdo)" }

            when (val first = responses.firstOrNull()) {
                is Message.Assistant -> first.copy(content = fullContent)
                else -> Message.Assistant(
                    content = fullContent,
                    attachments = emptyList(),
                    metaInfo = first?.metaInfo ?: ResponseMetaInfo.Empty,
                    finishReason = null
                )
            }
        }

        edge(nodeStart forwardTo think)
        edge(think forwardTo answer)
        edge(answer forwardTo nodeFinish onAssistantMessage { true })
    }

    val agent = AIAgent(
        promptExecutor = executor,
        strategy = strat,
        agentConfig = AIAgentConfig(
            prompt = prompt("chat") {
                system(
                    """
                    Fluxo em duas etapas:
                    1) pensar passo a passo (nó 'think');
                    2) responder usando o pensamento gerado (nó 'answer').
                    """.trimIndent()
                )
            },
            model = OpenRouterModels.DeepSeekV30324,
            maxAgentIterations = 5
        ),
        installFeatures = {
            install(EventHandler) {
                onNodeExecutionCompleted { ctx ->
                    when (ctx.node.name) {
                        "think" -> result.reasoning = (ctx.output as? Message.Response)?.content?.trim()
                        "answer" -> result.answer = (ctx.output as? Message.Response)?.content?.trim()
                    }
                }
            }
        }
    )

    agent.run("Explique a sequência de Fibonacci.")

    //  apresentação amigável
    println("\n🧠 RACIOCÍNIO (gerado pelo modelo)")
    println("--------------------------------------------------")
    println(result.reasoning ?: "(nenhum raciocínio gerado)")

    println("\n💬 RESPOSTA FINAL")
    println("--------------------------------------------------")
    println(result.answer ?: "(nenhuma resposta gerada)")
}

data class ReasoningResult (
    var reasoning :String? = null,
    var answer :String? = null
)
