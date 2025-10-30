// === Lab04.kt ===

import kotlinx.coroutines.runBlocking
import memory.MemoryManager
import memory.MemoryMessage

fun main() = runBlocking {
    val memory = MemoryManager(maxRecentMessages = 6)

    println("🧠 Memory Manager iniciado! Digite 'sair' para encerrar.\n")

    while (true) {
        print("👤 Você: ")
        val userInput = readlnOrNull()?.trim().orEmpty()
        if (userInput.equals("sair", ignoreCase = true)) break

        // Armazena entrada do usuário
        memory.addMessage(MemoryMessage.User(userInput))

        // Recupera contexto (aqui ainda só janela curta + resumos)
        val context = memory.buildContext()

        println("\n📜 Contexto atual:")
        context.forEachIndexed { i, msg ->
            println("${i + 1}. [${msg.role}] ${msg.content}")
        }

        // (placeholder para chamada ao modelo, por enquanto só ecoa)
        val responseText = "(resposta simulada a partir do contexto atual)"
        println("\n🤖 Assistente: $responseText\n")

        // Armazena resposta
        memory.addMessage(MemoryMessage.Assistant(responseText))
    }

    println("\n📘 Memória final armazenada:")
    memory.getAll().forEachIndexed { i, msg ->
        println("${i + 1}. [${msg.role}] ${msg.content}")
    }
}
