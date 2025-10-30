package agent

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.ext.agent.chatAgentStrategy
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openrouter.OpenRouterModels
import ai.koog.prompt.executor.llms.all.simpleOpenRouterExecutor
import memory.MemoryManager
import ai.koog.prompt.message.Message

object AgentFactory {

    fun createConversationalAgent(
        apiKey: String,
        memoryManager: MemoryManager,
        model: OpenRouterModels = OpenRouterModels.DeepSeekV30324,
        maxIterations: Int = 5
    ): AIAgent {
        val executor = simpleOpenRouterExecutor(apiKey)

        return AIAgent(
            promptExecutor = executor,
            strategy = chatAgentStrategy(),
            agentConfig = AIAgentConfig(
                prompt = prompt("chat") {
                    system(
                        """
                        Você é um assistente educado e informativo.
                        Responda de forma clara e objetiva.
                        Leve em conta o contexto das mensagens anteriores.
                        """.trimIndent()
                    )
                },
                model = model,
                maxAgentIterations = maxIterations
            ),
            installFeatures = {
                install(EventHandler) {
                    onAgentCompleted { ctx ->
                        val msg = Message.Assistant(ctx.result.toString())
                        memoryManager.addMessage(msg)
                    }
                }
            }
        )
    }
}
