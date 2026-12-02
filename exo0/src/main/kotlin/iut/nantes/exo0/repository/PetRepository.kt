package iut.nantes.exo0.repository

import org.springframework.data.jpa.repository.JpaRepository

interface PetRepository : JpaRepository<PetEntity, Int>
