package agent

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.agent.entity.AIAgentGraphStrategy
import ai.koog.agents.ext.agent.chatAgentStrategy
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openrouter.OpenRouterModels
import ai.koog.prompt.executor.llms.all.simpleOpenRouterExecutor
import ai.koog.prompt.llm.LLModel
import memory.MemoryManager
import ai.koog.prompt.message.Message
import memory.MemoryMessage
import strategy.linearChatStrategy

object AgentFactory {

    fun createConversationalAgent(
        apiKey: String,
        memoryManager: MemoryManager,
        model: LLModel = OpenRouterModels.DeepSeekV30324,
        maxIterations: Int = 5,
        strategy :AIAgentGraphStrategy<String, String> = linearChatStrategy,
        profile     : String = "um assistente educado e informativo"
    ): AIAgent<String, String> {
        val executor = simpleOpenRouterExecutor(apiKey)

        return AIAgent(
            promptExecutor = executor,
            strategy = strategy,
            agentConfig = AIAgentConfig(
                prompt = prompt("chat") {
                    system(
                        """
                        Você é $profile.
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
/*                    onNodeExecutionStarting { ctx ->
                        // Tenta extrair o prompt do contexto (se o nó for LLM-related)
                        val prompt = ctx.context.llm.prompt
                        println("\n🧾 === PROMPT ENVIADO AO MODELO ===")
                        prompt.messages.forEach { msg ->
                            println("[${msg.role}] ${msg.content}")
                        }
                        println("==================================\n")
                    }*/
/*                    onNodeExecutionCompleted { ctx ->
                        println("🔹 Node: ${ctx.node.name}, Output: ${ctx.output}")
                    }*/
                    onAgentCompleted { ctx ->
                        val text = ctx.result.toString()
                        memoryManager.addMessage(MemoryMessage.Assistant(text))
                        //println("✅ Final result: ${ctx.result}")
                    }
                }
            }
        )
    }
}
