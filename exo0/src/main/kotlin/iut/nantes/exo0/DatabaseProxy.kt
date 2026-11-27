package iut.nantes.exo0

import iut.nantes.exo0.controller.HumanDto
import iut.nantes.exo0.controller.PetDto
import iut.nantes.exo0.repository.HumanEntity
import iut.nantes.exo0.repository.HumanRepository
import org.springframework.stereotype.Service

@Service
class DatabaseProxy(private val humanRepository: HumanRepository) {
    fun savePet(pet: PetDto): PetDto {
        TODO()
    }

    fun findPetById(id: Int): PetDto? {
        TODO()
    }

    fun findAllPets(): List<PetDto> {
        TODO()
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

    private fun HumanEntity.toDto() = HumanDto(id, name)
}
