// === memory/MemoryStore.kt ===

package memory

/**
 * Define a interface para armazenamento de mensagens em memória.
 * Implementação inicial: simples lista em memória.
 */
interface MemoryStore {
    fun add(message: MemoryMessage)
    fun getAll(): List<MemoryMessage>
    fun clear()
}

/**
 * Implementação básica em memória volátil.
 */
class InMemoryStore : MemoryStore {
    private val messages = mutableListOf<MemoryMessage>()

    override fun add(message: MemoryMessage) {
        messages += message
    }

    override fun getAll(): List<MemoryMessage> = messages.toList()

    override fun clear() = messages.clear()
}
