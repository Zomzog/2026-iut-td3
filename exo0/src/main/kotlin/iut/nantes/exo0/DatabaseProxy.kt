package iut.nantes.exo0

import iut.nantes.exo0.controller.HumanDto
import iut.nantes.exo0.controller.PetDto
import iut.nantes.exo0.repository.HumanEntity
import iut.nantes.exo0.repository.HumanRepository
import iut.nantes.exo0.repository.PetEntity
import iut.nantes.exo0.repository.PetRepository
import org.springframework.stereotype.Service

@Service
class DatabaseProxy(
    private val humanRepository: HumanRepository,
    private val petRepository: PetRepository,
) {
    fun savePet(pet: PetDto): PetDto {
        return petRepository.save(pet.toEntity()).toDto()
    }

    fun findPetById(id: Int): PetDto? {
        return petRepository.findById(id).orElse(null)?.toDto()
    }

    fun findAllPets(): List<PetDto> {
        return petRepository.findAll().map { it.toDto() }
    }

    fun saveHuman(humanDto: HumanDto): HumanDto {
        val entity = HumanEntity(id = humanDto.humanId, name = humanDto.name)
        return humanRepository.save(entity).toDto()
    }

    fun findHumanById(id: Int): HumanDto? {
        return humanRepository.findById(id).orElse(null)?.toDto()
    }

    fun findAllHumans(): List<HumanDto> {
        return humanRepository.findAll().map { it.toDto() }
    }

    private fun PetDto.toEntity() = PetEntity(id = id, name = name, age = age, kind = kind)

    private fun PetEntity.toDto() = PetDto(id, name, age, kind)

    private fun HumanEntity.toDto() = HumanDto(id, name)
}
