## TD3

Cloner [https://github.com/Zomzog/2026-iut-td3.git](https://github.com/Zomzog/2026-iut-td3.git)

Sur le réseau de l'IUT, ajouter dans le fichier `gradle.properties` le contenu suivant :

```properties
systemProp.http.proxyHost=srv-proxy-etu-2.iut-nantes.univ-nantes.prive
systemProp.http.proxyPort=3128
systemProp.https.proxyHost=srv-proxy-etu-2.iut-nantes.univ-nantes.prive
systemProp.https.proxyPort=3128

```

Importer le projet dans votre IDE en utilisant gradle.

Les modifications sont à faire dans le module `exo0`.

Le module reprend le code de la fin du TD2 (exo 14) : l'entité `HumanEntity`, le `repository` `HumanRepository`
et les fonctions sur les humains de `DatabaseProxy` sont déjà écrits.
Les fonctions sur les animaux de `DatabaseProxy` ne servent pas dans ce TD, les laisser telles quelles.

Ranger les nouvelles entités dans le package `iut.nantes.exo0.repository`, avec `HumanEntity` (le test de l'exo 3 l'utilise).

La base H2 est en mémoire. Pour voir les tables créées par les relations, lancer l'application (`Exo0Application.kt`,
ou `./gradlew :exo0:bootRun`) et ouvrir la console [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
avec l'URL JDBC `jdbc:h2:mem:testdb`, l'utilisateur `sa` et le mot de passe `password`.

Les tests fournis ne doivent pas être modifiés, sauf si l'énoncé le demande.
La classe de test Base de HumanControllerTest vérifie le code de départ : elle passe dès le début et doit rester verte.

Pour lancer un test seul depuis la ligne de commande :

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Base'
```

## Exo 0 - OneToOne

Modifier `HumanDto` pour lui ajouter un attribut `contact`

```kotlin
data class HumanDto(val humanId: Int?, val name: String, val contact: ContactDto)
```

Créer une `entity` JPA `ContactEntity` qui correspond aux attributs de `ContactDto`.

À l'aide d'un `@OneToOne`, lier `HumanEntity` et `ContactEntity` de manière unidirectionnelle
(c'est-à-dire qu'on peut faire `human.contact.email`, mais pas `contact.human.name`).

Adapter les conversions entre `HumanDto` et `HumanEntity` pour prendre en compte le contact.

<details>
<summary>Indice</summary>

Voir la slide [« One-To-One unidirectionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-one-uni).

Enregistrer un humain doit aussi enregistrer son contact : regarder l'attribut `cascade` de `@OneToOne`.

</details>

La classe de test Exo0 de HumanControllerTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Exo0'
```

## Exo 1 - OneToOne bidirectionnel

Modifier la relation `@OneToOne` pour qu'elle soit bidirectionnelle :
on peut faire `human.contact.email`, et aussi `contact.human.name`.

Dans une relation bidirectionnelle, un seul côté est propriétaire (c'est lui qui porte la clé étrangère),
l'autre côté est l'inverse et le déclare avec `mappedBy`.

<details>
<summary>Indice</summary>

Voir la slide [« One-To-One bi-directionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-one-bi).

Le côté inverse est `ContactEntity` : sa propriété `human` doit être nullable (avec `null` par défaut),
pour pouvoir créer un contact avant son humain.

</details>

La classe de test Exo0 de HumanControllerTest doit toujours passer.

> **Remarque :** ce test passe aussi avec une relation unidirectionnelle : il ne prouve pas que la relation est bidirectionnelle.
> C'est le rôle de l'exo suivant.

## Exo 1b - Tester la relation

Dans `exo0/build.gradle.kts`, ajouter la dépendance de test `org.springframework.boot:spring-boot-starter-data-jpa-test`.

Écrire une classe de tests `HumanRepositoryTest` (dans `src/test/kotlin/iut/nantes/exo0/repository/`)
avec `@DataJpaTest`, qui prouve que la relation est bidirectionnelle :

1. enregistrer un humain et son contact avec `HumanRepository`,
2. vider le cache de JPA (`flush()` puis `clear()`), pour que la suite relise bien la base,
3. relire le **contact** depuis la base,
4. vérifier que `contact.human` est l'humain enregistré.

> **Remarque :** depuis Spring Boot 4, `@DataJpaTest` et `TestEntityManager` sont dans des packages différents des anciens tutoriels :
> `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` et `org.springframework.boot.jpa.test.autoconfigure.TestEntityManager`.

> **Astuce :** `TestEntityManager` fournit `flush()`, `clear()` et `find(classe, id)`, pratique dans un test JPA.

Ce test doit passer. Il ne compile pas (ou échoue) avec la relation unidirectionnelle de l'exo 0.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.repository.HumanRepositoryTest'
```

## Exo 2 - OneToMany

Modifier `HumanDto` pour lui ajouter un attribut `pets`

```kotlin
data class HumanDto(val humanId: Int?, val name: String, val contact: ContactDto, val pets: List<PetDto>)
```

Créer une `entity` JPA `PetEntity` qui correspond aux attributs de `PetDto`.

À l'aide d'un `@OneToMany`, lier `HumanEntity` et `PetEntity` de manière unidirectionnelle
(c'est-à-dire qu'on peut faire `human.pets`, mais pas `pet.human`).

Adapter les conversions entre `HumanDto` et `HumanEntity` pour prendre en compte les animaux.

<details>
<summary>Indice</summary>

Voir la slide [« One-To-Many unidirectionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-many-uni).

Pour une collection JPA, utiliser une `var` de type `MutableList` : JPA remplace la liste par la sienne.

Sans `@JoinColumn` sur le `@OneToMany`, JPA crée une table de jointure.
Avec `@JoinColumn(name = "human_id")`, la clé étrangère est une colonne `human_id` de la table de `PetEntity`.

Pour le type d'un `PetKind` dans l'entité, `@Enumerated(EnumType.STRING)` enregistre le nom de la valeur.

</details>

La classe de test Exo2 de HumanControllerTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Exo2'
```

## Exo 3 - OneToMany bidirectionnel

Modifier la relation `@OneToMany` pour qu'elle soit bidirectionnelle :
on peut faire `human.pets`, et aussi `pet.human`.

Comme pour la relation `@OneToOne`, un côté est propriétaire et l'autre est l'inverse (`mappedBy`).
Dans un `@OneToMany` / `@ManyToOne`, le côté propriétaire est toujours le `@ManyToOne` (la clé étrangère est dans la table de `PetEntity`).

<details>
<summary>Indice</summary>

Voir les slides [« Many-To-One »](https://zomzog.fr/iut-spring-kotlin/c3/#/many-to-one) et [« One-To-Many unidirectionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-many-uni).

C'est le `@ManyToOne` sur `PetEntity.human` qui enregistre le lien en base :
dans la conversion de `HumanDto` vers `HumanEntity`, il ne faut pas oublier de renseigner `human` sur chaque animal.

</details>

Le test Exo2 de HumanControllerTest doit toujours passer.

Il ne suffit pas à prouver que la relation est bidirectionnelle (il passe aussi sans).
Ouvrir `src/test/kotlin/iut/nantes/exo0/repository/Exo3Test.kt` et décommenter tout le fichier (sélectionner tout, puis `Ctrl+/`) :
ce test doit passer.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.repository.Exo3Test'
```

## Exo 4 (bonus) - Suppression d'un animal

> **Bonus :** cet exo est optionnel.

Ajouter un nouveau `endpoint` DELETE "/api/v1/humans/{humanId}/pets/{petId}" et les services requis.

Ce `endpoint` permet de supprimer un animal et répond 204 (No Content).

<details>
<summary>Indice</summary>

Dans `DatabaseProxy`, charger l'humain, retirer l'animal de sa liste `pets`, puis enregistrer l'humain.

Pour que l'animal retiré de la liste soit aussi supprimé de la base, voir la slide [`orphanRemoval`](https://zomzog.fr/iut-spring-kotlin/c3/#/orphan-removal) :
c'est une option du `@OneToMany`.

</details>

Dans `HumanControllerTest.kt`, le test de la classe Exo4 est commenté parce qu'il ne compile pas avant l'ajout de `contact` et `pets` à `HumanDto`.
Le décommenter (sélectionner les lignes commentées, puis `Ctrl+/`) : il doit passer.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Exo4'
```

## Exo Bonus - Requêtes dérivées

Spring Data génère les requêtes à partir du nom des méthodes du `repository` (voir la slide [« Jpa Repository Custom Query »](https://zomzog.fr/iut-spring-kotlin/c2/#/jpa-repository-custom-query)).

Ajouter deux paramètres optionnels à GET /api/v1/humans :

- `name` : ne renvoie que les humains dont le nom contient la valeur, sans tenir compte des majuscules (`?name=zorg` trouve `Zorglub`),
- `petKind` : ne renvoie que les humains qui ont au moins un animal de ce type (`?petKind=CAT`).

Sans paramètre, tous les humains sont renvoyés.

<details>
<summary>Indice</summary>

Ajouter deux méthodes au `HumanRepository`, sans écrire de requête :
`findByNameContainingIgnoreCase(name: String)` et `findByPetsKind(kind: PetKind)`.

</details>

La classe de test ExoBonusQueries de HumanControllerTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$ExoBonusQueries'
```
