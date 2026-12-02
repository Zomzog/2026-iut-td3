package iut.nantes.exo8.client

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThan
import assertk.assertions.isNull
import assertk.assertions.messageContains
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import iut.nantes.exo8.MockWebServerTest
import mockwebserver3.MockResponse
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.test.Test

@SpringBootTest(properties = ["custom.client.api-key=test-key"])
class WebClientServiceTest : MockWebServerTest() {
    @Autowired
    lateinit var service: WebClientService

    @Nested
    inner class Exo13 {
        @Test
        fun `hello calls GET api v1 hello`() {
            server.enqueue(helloResponse("Hello, World!"))

            val hello = service.hello()

            assertThat(hello).isEqualTo(HelloDto("Hello, World!"))
            val request = nextRequest()
            assertThat(request.method).isEqualTo("GET")
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/hello")
        }
    }

    @Nested
    inner class Exo14 {
        @Test
        fun `hello sends the query param name=World`() {
            server.enqueue(helloResponse("Hello, World!"))

            service.hello()

            val request = nextRequest()
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/hello")
            assertThat(request.url.queryParameter("name")).isEqualTo("World")
        }
    }

    @Nested
    inner class Exo15 {
        @Test
        fun `noHello calls POST api v1 noHello with a body`() {
            server.enqueue(helloResponse("No hello..."))

            val hello = service.noHello()

            assertThat(hello).isEqualTo(HelloDto("No hello..."))
            val request = nextRequest()
            assertThat(request.method).isEqualTo("POST")
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/noHello")
            assertThat(request.headers["Content-Type"]).isEqualTo("application/json")
            assertThat(request.body?.utf8()).isEqualTo("""{"message":"No hello"}""")
        }
    }

    @Nested
    inner class Exo16Partie1 {
        @Test
        fun `every call sends the api key from the configuration`() {
            server.enqueue(helloResponse())
            server.enqueue(helloResponse())

            service.hello()
            service.noHello()

            // Les tests fixent custom.client.api-key à test-key (voir @SpringBootTest en haut de la classe)
            assertThat(nextRequest().headers["X-API-KEY"]).isEqualTo("test-key")
            assertThat(nextRequest().headers["X-API-KEY"]).isEqualTo("test-key")
        }
    }

    @Nested
    inner class Exo16Partie2 {
        // TraceIdService renvoie un UUID aléatoire : le mock permet de connaître les valeurs envoyées
        @MockkBean
        lateinit var traceIdService: TraceIdService

        @Test
        fun `hello sends a new trace id at each call`() {
            every { traceIdService.traceId() } returnsMany listOf("trace-1", "trace-2")
            server.enqueue(helloResponse())
            server.enqueue(helloResponse())

            service.hello()
            service.hello()

            assertThat(nextRequest().headers["X-TRACE-ID"]).isEqualTo("trace-1")
            assertThat(nextRequest().headers["X-TRACE-ID"]).isEqualTo("trace-2")
        }

        @Test
        fun `noHello sends no trace id`() {
            every { traceIdService.traceId() } returns "trace-1"
            server.enqueue(helloResponse())

            service.noHello()

            // Le header X-TRACE-ID est propre à hello() : il ne doit pas être ajouté à tous les appels
            assertThat(nextRequest().headers["X-TRACE-ID"]).isNull()
        }
    }

    @Nested
    inner class Exo17 {
        @Test
        fun `a 500 gives a MyInternalError`() {
            server.enqueue(MockResponse.Builder().code(500).build())

            assertFailure { service.error() }.isInstanceOf(MyInternalError::class)

            val request = nextRequest()
            assertThat(request.method).isEqualTo("GET")
            assertThat(request.url.encodedPath).isEqualTo("/api/v1/error")
        }

        @Test
        fun `a 503 gives a MyInternalError too`() {
            server.enqueue(MockResponse.Builder().code(503).build())

            assertFailure { service.error() }.isInstanceOf(MyInternalError::class)
        }

        @Test
        fun `a 200 gives no error`() {
            server.enqueue(MockResponse.Builder().code(200).build())

            service.error()
        }
    }

    @Nested
    inner class Bonus1 {
        @Test
        fun `flakyHello retries the 503 until a success`() {
            server.enqueue(MockResponse.Builder().code(503).build())
            server.enqueue(MockResponse.Builder().code(503).build())
            server.enqueue(helloResponse("Hello, World!"))

            val hello = service.flakyHello()

            assertThat(hello).isEqualTo(HelloDto("Hello, World!"))
            repeat(3) {
                assertThat(nextRequest().url.encodedPath).isEqualTo("/api/v1/flaky")
            }
        }

        @Test
        fun `flakyHello rethrows the last error after 3 retries`() {
            repeat(4) { server.enqueue(MockResponse.Builder().code(503).build()) }

            // L'erreur du dernier appel (503), pas une erreur « Retries exhausted »
            assertFailure { service.flakyHello() }.messageContains("503")

            repeat(4) { nextRequest() }
            assertThat(server.takeRequest(500, TimeUnit.MILLISECONDS)).isNull()
        }

        @Test
        fun `flakyHello does not retry a 4xx`() {
            server.enqueue(MockResponse.Builder().code(400).build())

            assertFailure { service.flakyHello() }.messageContains("400")

            nextRequest()
            assertThat(server.takeRequest(500, TimeUnit.MILLISECONDS)).isNull()
        }

        @Test
        fun `slowHello gives up after 500 ms`() {
            server.enqueue(helloResponse().newBuilder().headersDelay(2, TimeUnit.SECONDS).build())
            val start = System.nanoTime()

            // block() enveloppe la TimeoutException (exception vérifiée) dans une RuntimeException
            assertFailure { service.slowHello() }
                .transform { it.cause ?: it }
                .isInstanceOf(TimeoutException::class)

            assertThat(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)).isLessThan(1500L)
            assertThat(nextRequest().url.encodedPath).isEqualTo("/api/v1/slow")
        }
    }
}
