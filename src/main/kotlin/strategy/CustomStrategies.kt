package strategy

import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.dsl.extension.onAssistantMessage

// 🔹 Strategy linear: start → answer → finish
        val linearChatStrategy = strategy<String, String>("linear-chat") {
            val answer by nodeLLMRequest("answer")
            edge(nodeStart forwardTo answer)
            // finaliza assim que houver uma mensagem do assistente (sempre true)
            edge(answer forwardTo nodeFinish onAssistantMessage { true })
        }