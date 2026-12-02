package iut.nantes.exo8.client

import org.springframework.stereotype.Service

@Service
class WebClientService {
    fun hello(): HelloDto? {
        TODO()
    }

    fun noHello(): HelloDto? {
        TODO()
    }

    fun error() {
        TODO()
    }

    /** Bonus 1. */
    fun flakyHello(): HelloDto? {
        TODO()
    }

    /** Bonus 1. */
    fun slowHello(): HelloDto? {
        TODO()
    }
}
