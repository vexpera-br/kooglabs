package memory

import ai.koog.prompt.executor.embeddings.simpleOpenRouterEmbeddingExecutor
import ai.koog.prompt.executor.clients.openrouter.OpenRouterEmbeddings
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.sqrt

@Serializable
data class StoredVector(
    val content: String,
    val vector: List<Double>
)

class VectorMemoryStore(
    private val apiKey: String,
    private val storageFile: File = File("vector_memory.json")
) {
    private val json = Json { prettyPrint = true }
    private val memory = mutableListOf<StoredVector>()
    private val embedder = simpleOpenRouterEmbeddingExecutor(apiKey)

    init {
        if (storageFile.exists()) {
            val data = json.decodeFromString<List<StoredVector>>(storageFile.readText())
            memory.addAll(data)
        }
    }

    suspend fun add(text: String) {
        val vec = embedder.embed(
            text,
            model = OpenRouterEmbeddings.OpenAI_TextEmbedding_3_Small
        )
        memory.add(StoredVector(text, vec))
        persist()
    }

    fun search(query: String, topK: Int = 3): List<String> {
        if (memory.isEmpty()) return emptyList()
        val queryVec = normalize(embedder.embedBlocking(query))
        return memory
            .map { it.content to cosineSim(queryVec, normalize(it.vector)) }
            .sortedByDescending { it.second }
            .take(topK)
            .map { it.first }
    }

    private fun persist() {
        storageFile.writeText(json.encodeToString(memory))
    }

    private fun normalize(v: List<Double>): List<Double> {
        val norm = sqrt(v.sumOf { it * it })
        return if (norm == 0.0) v else v.map { it / norm }
    }

    private fun cosineSim(a: List<Double>, b: List<Double>): Double =
        a.zip(b).sumOf { it.first * it.second }
}
