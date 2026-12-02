package iut.nantes.exo8.config

import org.springframework.context.annotation.Configuration

/** Les beans des clients HTTP (exos 8 et 13). */
@Configuration
class HttpClientConfig(private val clientProperties: ClientProperties)
