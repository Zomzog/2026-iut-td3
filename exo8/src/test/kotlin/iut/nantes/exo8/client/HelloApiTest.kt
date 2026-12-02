package iut.nantes.exo8.client

// Bonus 2 : décommenter tout le fichier (sélectionner tout, puis Ctrl+/) une fois l'interface `HelloApi` créée.
// Tant qu'elle n'existe pas, ce fichier ne compile pas.
//
//import assertk.assertThat
//import assertk.assertions.isEqualTo
//import iut.nantes.exo8.MockWebServerTest
//import org.springframework.beans.factory.annotation.Autowired
//import org.springframework.boot.test.context.SpringBootTest
//import kotlin.test.Test
//
//@SpringBootTest(properties = ["custom.client.api-key=test-key"])
//class HelloApiTest : MockWebServerTest() {
//    @Autowired
//    lateinit var helloApi: HelloApi
//
//    @Test
//    fun `hello calls GET api v1 hello with the name and the api key`() {
//        server.enqueue(helloResponse("Hello, World!"))
//
//        val hello = helloApi.hello("World")
//
//        assertThat(hello).isEqualTo(HelloDto("Hello, World!"))
//        val request = nextRequest()
//        assertThat(request.method).isEqualTo("GET")
//        assertThat(request.url.encodedPath).isEqualTo("/api/v1/hello")
//        assertThat(request.url.queryParameter("name")).isEqualTo("World")
//        assertThat(request.headers["X-API-KEY"]).isEqualTo("test-key")
//    }
//
//    @Test
//    fun `noHello calls POST api v1 noHello with a body`() {
//        server.enqueue(helloResponse("No hello..."))
//
//        val hello = helloApi.noHello(HelloDto("No hello"))
//
//        assertThat(hello).isEqualTo(HelloDto("No hello..."))
//        val request = nextRequest()
//        assertThat(request.method).isEqualTo("POST")
//        assertThat(request.url.encodedPath).isEqualTo("/api/v1/noHello")
//        assertThat(request.body?.utf8()).isEqualTo("""{"message":"No hello"}""")
//    }
//}
