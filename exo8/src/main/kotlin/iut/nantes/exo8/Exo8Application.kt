package iut.nantes.exo8

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class Exo8Application

fun main(args: Array<String>) {
    runApplication<Exo8Application>(*args)
}
