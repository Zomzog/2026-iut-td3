package iut.nantes.exo0.repository

import iut.nantes.exo0.controller.PetKind
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id

@Entity
class PetEntity(
    @Id
    @GeneratedValue
    var id: Int? = null,
    var name: String = "",
    var age: Int = 0,
    @Enumerated(EnumType.STRING)
    var kind: PetKind = PetKind.CAT,
)
