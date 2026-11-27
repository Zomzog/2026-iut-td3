package iut.nantes.exo0.repository

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id

@Entity
class HumanEntity(
    @Id
    @GeneratedValue
    var id: Int? = null,
    var name: String = "",
)
