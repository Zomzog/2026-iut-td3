package iut.nantes.exo0.repository

// Exo 6 : décommenter tout le fichier (sélectionner tout, puis Ctrl+/) une fois `HobbyEntity.humans` créé.
// Tant que la relation n'est pas bidirectionnelle, ce fichier ne compile pas.
//
//import assertk.assertThat
//import assertk.assertions.containsExactlyInAnyOrder
//import iut.nantes.exo0.DatabaseProxy
//import iut.nantes.exo0.controller.ContactDto
//import iut.nantes.exo0.controller.HumanDto
//import org.springframework.beans.factory.annotation.Autowired
//import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
//import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager
//import org.springframework.context.annotation.Import
//import kotlin.test.Test
//
//@DataJpaTest
//@Import(DatabaseProxy::class)
//class Exo6Test {
//    @Autowired
//    lateinit var databaseProxy: DatabaseProxy
//
//    @Autowired
//    lateinit var entityManager: TestEntityManager
//
//    @Test
//    fun `a hobby knows its humans`() {
//        databaseProxy.saveHuman(HumanDto(null, "Joe", ContactDto("Joe@Doe.pom"), emptyList(), listOf("Kendama")))
//        databaseProxy.saveHuman(HumanDto(null, "Jane", ContactDto("Jane@Doe.pom"), emptyList(), listOf("Kendama")))
//        entityManager.flush()
//        entityManager.clear()
//
//        val hobby = entityManager.entityManager
//            .createQuery("select h from HobbyEntity h where h.name = 'Kendama'", HobbyEntity::class.java)
//            .singleResult
//
//        assertThat(hobby.humans.map { it.name }).containsExactlyInAnyOrder("Joe", "Jane")
//    }
//}
