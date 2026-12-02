package iut.nantes.exo8.client

import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TraceIdService {
    fun traceId(): String = UUID.randomUUID().toString()
}
