package iut.nantes.exo0.repository

// Exo 2 : décommenter tout le fichier (sélectionner tout, puis Ctrl+/) une fois `ContactEntity.human` créé.
// Tant que la relation n'est pas bidirectionnelle, ce fichier ne compile pas.
//
//import assertk.assertThat
//import assertk.assertions.isEqualTo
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
//class Exo2Test {
//    @Autowired
//    lateinit var databaseProxy: DatabaseProxy
//
//    @Autowired
//    lateinit var entityManager: TestEntityManager
//
//    @Test
//    fun `a contact knows its human`() {
//        databaseProxy.saveHuman(HumanDto(null, "Joe", ContactDto("Joe@Doe.pom")))
//        entityManager.flush()
//        entityManager.clear()
//
//        val contact = entityManager.entityManager
//            .createQuery("select c from ContactEntity c where c.email = 'Joe@Doe.pom'", ContactEntity::class.java)
//            .singleResult
//
//        assertThat(contact.human?.name).isEqualTo("Joe")
//    }
//}
