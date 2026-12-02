package iut.nantes.exo8

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.QueueDispatcher
import mockwebserver3.RecordedRequest
import org.junit.jupiter.api.BeforeEach
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import java.util.concurrent.TimeUnit

/**
 * Un faux web-service (MockWebServer) pour les tests des clients HTTP.
 *
 * - `server.enqueue(...)` prépare la prochaine réponse du faux serveur,
 * - [nextRequest] renvoie la requête que le client lui a envoyée (méthode, chemin, paramètres, `headers`, `body`).
 *
 * Son URL remplace `custom.client.base-url` pendant les tests.
 */
abstract class MockWebServerTest {
    companion object {
        val server = MockWebServer().apply { start() }

        @JvmStatic
        @DynamicPropertySource
        fun clientProperties(registry: DynamicPropertyRegistry) {
            registry.add("custom.client.base-url") { server.url("/").toString().removeSuffix("/") }
        }
    }

    @BeforeEach
    fun resetServer() {
        // Sans réponse préparée, le faux serveur répond 404 au lieu d'attendre indéfiniment
        server.dispatcher = QueueDispatcher().apply { setFailFast(true) }
        while (server.takeRequest(0, TimeUnit.SECONDS) != null) {
            // on oublie les requêtes des tests précédents
        }
    }

    /** La prochaine requête reçue par le faux serveur. */
    fun nextRequest(): RecordedRequest =
        server.takeRequest(5, TimeUnit.SECONDS) ?: error("Le faux serveur n'a reçu aucune requête")

    /** Une réponse 200 avec un `HelloDto` en JSON. */
    fun helloResponse(message: String = "Hello, World!"): MockResponse = MockResponse.Builder()
        .code(200)
        .addHeader("Content-Type", "application/json")
        .body("""{"message": "$message"}""")
        .build()
}
