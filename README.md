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

Le TD est découpé en deux modules, indépendants l'un de l'autre :

| Module | Exos | Sujet |
|---|---|---|
| `exo0` | 0 à 7 | relations JPA |
| `exo8` | 8 à 17 | clients HTTP : `RestClient` puis `WebClient` |

Les bonus, optionnels, sont regroupés à la fin : chacun indique son module et l'exo après lequel le faire.

Les tests fournis ne doivent pas être modifiés, sauf si l'énoncé le demande.

Pour lancer un test seul depuis la ligne de commande :

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Base'
```

## Relations JPA

Les exos 0 à 7 se font dans le module `exo0`.

Le module reprend le code de la fin du TD2 (exo 18) : l'entité `HumanEntity`, le `repository` `HumanRepository`
et les fonctions sur les humains de `DatabaseProxy` sont déjà écrits.
La partie animaux est écrite elle aussi : l'entité `PetEntity`, le `repository` `PetRepository`
et les fonctions sur les animaux de `DatabaseProxy` (`savePet`, `findPetById`, `findAllPets`), utilisées par `PetController`.

La base H2 est en mémoire. Pour voir les tables créées par les relations, lancer l'application (`Exo0Application.kt`,
ou `./gradlew :exo0:bootRun`) et ouvrir la console [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
avec l'URL JDBC `jdbc:h2:mem:testdb`, l'utilisateur `sa` et le mot de passe `password`.

La classe de test Base de HumanControllerTest vérifie le code de départ : elle passe dès le début et doit rester verte.

### Exo 0 - Tester avec Spring

La partie animaux du squelette n'a pas de test. Avant de modifier le code, écrire des tests qui vérifient son fonctionnement,
d'abord avec toute l'application démarrée (`@SpringBootTest`), puis avec la seule couche JPA (`@DataJpaTest`).

#### Partie 1 - `@SpringBootTest`

Créer la classe de test `DatabaseProxySpringBootTest` dans `src/test/kotlin/iut/nantes/exo0/`, annotée `@SpringBootTest`,
avec trois tests sur `DatabaseProxy` :

1. `savePet` renvoie l'animal avec un `id` généré, et `findPetById` avec cet `id` renvoie le même animal ;
2. `findAllPets` contient l'animal enregistré ;
3. `findPetById(999999)` renvoie `null`.

<details>
<summary>Indice</summary>

Voir la slide [« Tests d'intégration »](https://zomzog.fr/iut-spring-kotlin/c1/#/integration-test) (cours 1).

</details>

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.DatabaseProxySpringBootTest'
```

#### Partie 2 - `@DataJpaTest`

Dans `exo0/build.gradle.kts`, ajouter la dépendance
`testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")` (puis recharger le projet Gradle).

Créer la classe de test `DatabaseProxyJpaTest` dans le même dossier, annotée `@DataJpaTest`, avec les trois mêmes tests.

<details>
<summary>Indice</summary>

Voir la slide [« Test Jpa »](https://zomzog.fr/iut-spring-kotlin/c3/#/test-jpa).

Astuce : `@DataJpaTest` ne démarre que la couche JPA, `DatabaseProxy` n'y existe pas.
Créer soi-même son instance, avec les `repositories` injectés dans le test.

</details>

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.DatabaseProxyJpaTest'
```

### Exo 1 - OneToOne

Modifier `HumanDto` pour lui ajouter un attribut `contact`

```kotlin
data class HumanDto(val humanId: Int?, val name: String, val contact: ContactDto)
```

La classe `ContactDto` est déjà écrite, dans le même fichier que `HumanDto`.

Créer une `entity` JPA `ContactEntity` qui correspond aux attributs de `ContactDto` (un identifiant et un `email`).

À l'aide d'un `@OneToOne`, lier `HumanEntity` et `ContactEntity` de manière unidirectionnelle
(c'est-à-dire qu'on peut faire `human.contact.email`, mais pas `contact.human.name`).

Adapter les conversions entre `HumanDto` et `HumanEntity` (dans `DatabaseProxy`) pour prendre en compte le contact :
le contact envoyé dans le `body` du POST doit être enregistré, puis renvoyé par les GET.

<details>
<summary>Indice</summary>

Voir les slides
[« One-To-One unidirectionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-one-uni) et
[« Cascades »](https://zomzog.fr/iut-spring-kotlin/c3/#/cascades).

</details>

La classe de test Exo1 de HumanControllerTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Exo1'
```

### Exo 2 - OneToOne bidirectionnel

Modifier la relation `@OneToOne` pour qu'elle soit bidirectionnelle :
on peut faire `human.contact.email`, et aussi `contact.human.name`.

Le côté inverse est `ContactEntity`, avec une propriété `human` : ce sont les noms qu'utilise le test fourni.

<details>
<summary>Indice</summary>

Voir la slide [« One-To-One bi-directionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-one-bi).

</details>

La classe de test Exo1 de HumanControllerTest doit toujours passer.

Dans `Exo2Test.kt` et décommenter tout le fichier ce test doit passer.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.repository.Exo2Test'
```

### Exo 3 - OneToMany

Modifier `HumanDto` pour lui ajouter un attribut `pets`

```kotlin
data class HumanDto(val humanId: Int?, val name: String, val contact: ContactDto, val pets: List<PetDto> = emptyList())
```

La valeur par défaut garde valides les `HumanDto` créés sans animal (le test de l'exo 2 en crée un).

`PetDto` et l'entité `PetEntity` sont déjà écrits : c'est la partie animaux du squelette, testée à l'exo 0.

À l'aide d'un `@OneToMany`, lier `HumanEntity` et `PetEntity` de manière unidirectionnelle
(c'est-à-dire qu'on peut faire `human.pets`, mais pas `pet.human`).

Adapter les conversions entre `HumanDto` et `HumanEntity` pour prendre en compte les animaux.
Chaque animal renvoyé par l'API porte l'identifiant que la base lui a donné.

<details>
<summary>Indice</summary>

Voir la slide [« One-To-Many unidirectionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-many-uni).

</details>

La classe de test Exo3 de HumanControllerTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Exo3'
```

### Exo 4 - OneToMany bidirectionnel

Modifier la relation `@OneToMany` pour qu'elle soit bidirectionnelle :
on peut faire `human.pets`, et aussi `pet.human`.

<details>
<summary>Indice</summary>

Voir les slides
[« One-To-Many bi-directionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/one-to-many-bi) et
[« Many-To-One »](https://zomzog.fr/iut-spring-kotlin/c3/#/many-to-one).

</details>

Le test Exo3 de HumanControllerTest doit toujours passer.

Dans `Exo4Test.kt` et décommenter tout le fichier, ce test doit passer.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.repository.Exo4Test'
```

### Exo 5 - ManyToMany

Un humain peut avoir plusieurs hobbies, et un même hobby peut être partagé par plusieurs humains :
c'est une relation plusieurs-à-plusieurs.

Modifier `HumanDto` pour lui ajouter un attribut `hobbies`, la liste des noms de ses hobbies :

```kotlin
data class HumanDto(
    val humanId: Int?,
    val name: String,
    val contact: ContactDto,
    val pets: List<PetDto> = emptyList(),
    val hobbies: List<String> = emptyList(),
)
```

La valeur par défaut garde valides les `HumanDto` créés sans hobby (le test de l'exo 7 en crée un).

Créer une `entity` JPA `HobbyEntity`, avec un identifiant et un `name`.
Le `name` d'un hobby est unique : une seule ligne par nom en base.

À l'aide d'un `@ManyToMany`, lier `HumanEntity` et `HobbyEntity` de manière unidirectionnelle
(on peut faire `human.hobbies`, mais pas `hobby.humans`), avec une table de jointure `human_hobby`
(colonnes `human_id` et `hobby_id`).

Adapter les conversions entre `HumanDto` et `HumanEntity` : un hobby qui existe déjà en base est réutilisé,
sinon il est créé. Deux humains qui ont le hobby « Kendama » partagent la même ligne de `HobbyEntity`.

Si `DatabaseProxy` reçoit une nouvelle dépendance, adapter `DatabaseProxyJpaTest` (exo 0), qui crée son instance.

<details>
<summary>Indice</summary>

Voir les slides
[« Many-To-Many »](https://zomzog.fr/iut-spring-kotlin/c3/#/many-to-many),
[« Cascades »](https://zomzog.fr/iut-spring-kotlin/c3/#/cascades) et
[« Jpa Repository Custom Query »](https://zomzog.fr/iut-spring-kotlin/c2/#/jpa-repository-custom-query) (cours 2).

</details>

La classe de test Exo5 de HumanControllerTest doit passer sans y apporter de modifications. Le test
`two humans share the same hobby` compte les hobbies en JPQL : il utilise les noms `HobbyEntity` et `name` de l'énoncé.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Exo5'
```

### Exo 6 - ManyToMany bidirectionnel

Modifier la relation `@ManyToMany` pour qu'elle soit bidirectionnelle :
on peut faire `human.hobbies`, et aussi `hobby.humans` (les humains qui ont ce hobby).

<details>
<summary>Indice</summary>

Voir la slide [« Many-To-Many bi-directionnel »](https://zomzog.fr/iut-spring-kotlin/c3/#/many-to-many-bi).

</details>

La classe de test Exo5 de HumanControllerTest doit toujours passer.

Dans `Exo6Test.kt`
et décommenter tout le fichier ce test doit passer.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.repository.Exo6Test'
```

### Exo 7 - Suppression d'un animal

Ajouter un nouveau `endpoint` DELETE "/api/v1/humans/{humanId}/pets/{petId}" et les services requis.

Ce `endpoint` permet de supprimer un animal et répond 204 (No Content). L'animal doit être supprimé de la base, pas
seulement retiré de la liste `pets` de son humain : le test le vérifie en JPQL.

<details>
<summary>Indice</summary>

Voir la slide [« orphanRemoval »](https://zomzog.fr/iut-spring-kotlin/c3/#/orphan-removal).

</details>

Dans `HumanControllerTest.kt`, le test de la classe Exo7 est commenté parce qu'il ne compile pas avant l'ajout de
`contact` et `pets` à `HumanDto`. Le décommenter (sélectionner les lignes commentées, puis `Ctrl+/`) : il doit passer,
sans casser les autres classes de test.

```bash
./gradlew :exo0:test --tests 'iut.nantes.exo0.controller.HumanControllerTest$Exo7'
```

## Clients HTTP

Les exos 8 à 17 se font dans le module `exo8`. Ce module appelle un web-service : il ne démarre pas de serveur web.

Dans le package `iut.nantes.exo8` :

- `client` : `HelloDto`, `MyInternalError`, `TraceIdService` (exos 11 et 16), et les deux services dont les fonctions
  sont à écrire, `RestClientService` (exos 8 à 12) et `WebClientService` (exos 13 à 17) ;
- `config` : `ClientProperties` lit `custom.client.base-url` dans `application.yml`, et `HttpClientConfig` accueillera
  les beans des clients.

Les tests remplacent le vrai web-service par un faux serveur, MockWebServer (voir `MockWebServerTest`) : chaque test
prépare la réponse du faux serveur, appelle le service, puis vérifie la requête que le faux serveur a reçue (méthode,
chemin, paramètres, `headers`, `body`). Pendant les tests, l'URL du faux serveur remplace `custom.client.base-url`, et
`custom.client.api-key` vaut `test-key`.

### Exo 8 - RestClient : GET

Dans `exo8/build.gradle.kts`, ajouter la dépendance
`implementation("org.springframework.boot:spring-boot-starter-restclient")` (puis recharger le projet Gradle). Depuis
Spring Boot 4, chaque client HTTP a son starter.

Dans `HttpClientConfig`, déclarer un bean `RestClient`, construit à partir du `RestClient.Builder` fourni par Spring
Boot, avec pour URL de base `clientProperties.baseUrl`.

Injecter ce `RestClient` dans `RestClientService`, puis écrire `hello()` : un appel GET à `/api/v1/hello`
(sans répéter l'URL de base), qui renvoie le `HelloDto` reçu.

<details>
<summary>Indice</summary>

Voir les slides
[« RestClient : création et appels »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-calls) et
[« RestClient : le builder préconfiguré »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-builder).

</details>

La classe de test Exo8 de RestClientServiceTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.RestClientServiceTest$Exo8'
```

### Exo 9 - RestClient : paramètre de requête

Modifier `hello()` pour ajouter le paramètre de requête (query param) `name=World` : l'URL appelée devient
`/api/v1/hello?name=World`.

<details>
<summary>Indice</summary>

Voir la slide [« RestClient : création et appels »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-calls).

</details>

La classe de test Exo9 de RestClientServiceTest doit passer sans y apporter de modifications, sans casser la classe
Exo8.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.RestClientServiceTest$Exo9'
```

### Exo 10 - RestClient : POST

Écrire `noHello()` : un appel POST à `/api/v1/noHello`, avec en `body` `HelloDto("No hello")` (envoyé en JSON),
qui renvoie le `HelloDto` reçu.

<details>
<summary>Indice</summary>

Voir la slide [« RestClient : création et appels »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-calls).

</details>

La classe de test Exo10 de RestClientServiceTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.RestClientServiceTest$Exo10'
```

### Exo 11 - RestClient : headers

#### Partie 1 - header commun

Le web-service demande une clé d'API : chaque appel de `RestClientService` doit envoyer le header `X-API-KEY`.
La clé est déjà dans `application.yml`, sous `custom.client.api-key`.

Ce header est le même pour tous les appels : le déclarer une seule fois, dans le bean `RestClient` de
`HttpClientConfig`, et pas dans chaque fonction de `RestClientService`.

<details>
<summary>Indice</summary>

Voir les slides « ConfigurationProperties » (cours 2) et
[« RestClient : création et appels »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-calls).

</details>

La classe de test Exo11Partie1 de RestClientServiceTest doit passer sans y apporter de modifications, sans casser les
classes Exo8 à Exo10. Elle vérifie que la valeur vient bien de la configuration : pendant les tests,
`custom.client.api-key` vaut `test-key`.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.RestClientServiceTest$Exo11Partie1'
```

#### Partie 2 - header par appel

`hello()` doit aussi envoyer le header `X-TRACE-ID`, avec un nouvel identifiant à chaque appel, donné par `traceId()`
de `TraceIdService` (déjà écrit).

Ce header ne concerne que `hello()` : le déclarer dans `hello()`, et pas dans le bean `RestClient`.

<details>
<summary>Indice</summary>

Voir la slide [« RestClient : création et appels »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-calls).

</details>

La classe de test Exo11Partie2 de RestClientServiceTest doit passer sans y apporter de modifications, sans casser les
classes précédentes. `TraceIdService` renvoie un UUID aléatoire : pour connaître les valeurs envoyées, le test le
remplace par un mock (voir la slide « Avec Mockk », cours 1). Elle vérifie aussi que `noHello()` n'envoie pas ce
header.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.RestClientServiceTest$Exo11Partie2'
```

### Exo 12 - RestClient : erreur 5xx

Écrire `error()` : un appel GET à `/api/v1/error`. La réponse n'a pas de `body`.

Si le web-service répond une erreur serveur (un statut 5xx), `error()` doit lancer une exception `MyInternalError`.
Si la réponse est un succès (2xx), `error()` se termine sans erreur.

<details>
<summary>Indice</summary>

Voir les slides
[« Par défaut, `retrieve()` lève une exception »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-errors) et
[« Gestion d'erreur : onStatus »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-on-status).

Astuce : la réponse n'a pas de `body`. Plutôt que la syntaxe complète du cours (`body<…>()`),
terminer l'appel par `toBodilessEntity()`.

</details>

La classe de test Exo12 de RestClientServiceTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.RestClientServiceTest$Exo12'
```

### Exo 13 - WebClient : GET

Les exos 13 à 17 refont les exos 8 à 12 avec `WebClient`, dans `WebClientService`.

Dans `exo8/build.gradle.kts`, ajouter la dépendance
`implementation("org.springframework.boot:spring-boot-starter-webclient")` (puis recharger le projet Gradle).

Dans `HttpClientConfig`, déclarer un bean `WebClient`, construit à partir du `WebClient.Builder` fourni par Spring Boot,
avec pour URL de base `clientProperties.baseUrl`.

Injecter ce `WebClient` dans `WebClientService`, puis écrire `hello()` : un appel GET à `/api/v1/hello`,
qui renvoie le `HelloDto` reçu.

<details>
<summary>Indice</summary>

Voir les slides
[« WebClient : création »](https://zomzog.fr/iut-spring-kotlin/c3/#/web-client-create) et
[« WebClient : appel »](https://zomzog.fr/iut-spring-kotlin/c3/#/web-client-call).

</details>

La classe de test Exo13 de WebClientServiceTest doit passer sans y apporter de modifications, sans casser
RestClientServiceTest.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.WebClientServiceTest$Exo13'
```

### Exo 14 - WebClient : paramètre de requête

Comme à l'exo 9, modifier `hello()` de `WebClientService` pour ajouter le paramètre de requête `name=World`.

La classe de test Exo14 de WebClientServiceTest doit passer sans y apporter de modifications, sans casser la classe
Exo13.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.WebClientServiceTest$Exo14'
```

### Exo 15 - WebClient : POST

Comme à l'exo 10, écrire `noHello()` de `WebClientService` : un appel POST à `/api/v1/noHello`,
avec en `body` `HelloDto("No hello")`, qui renvoie le `HelloDto` reçu.

<details>
<summary>Indice</summary>

Voir la slide [« WebClient : appel »](https://zomzog.fr/iut-spring-kotlin/c3/#/web-client-call).

</details>

La classe de test Exo15 de WebClientServiceTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.WebClientServiceTest$Exo15'
```

### Exo 16 - WebClient : headers

#### Partie 1 - header commun

Comme à l'exo 11, chaque appel de `WebClientService` doit envoyer le header `X-API-KEY`, avec pour valeur
`custom.client.api-key`. Le déclarer une seule fois, dans le bean `WebClient` de `HttpClientConfig`.

La classe de test Exo16Partie1 de WebClientServiceTest doit passer sans y apporter de modifications, sans casser les
classes Exo13 à Exo15.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.WebClientServiceTest$Exo16Partie1'
```

#### Partie 2 - header par appel

Comme à l'exo 11, `hello()` de `WebClientService` doit aussi envoyer le header `X-TRACE-ID`, avec la valeur donnée par
`traceId()` de `TraceIdService`. Le déclarer dans `hello()`, et pas dans le bean `WebClient`.

La classe de test Exo16Partie2 de WebClientServiceTest doit passer sans y apporter de modifications, sans casser les
classes précédentes.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.WebClientServiceTest$Exo16Partie2'
```

### Exo 17 - WebClient : erreur 5xx

Comme à l'exo 12, écrire `error()` de `WebClientService` : un appel GET à `/api/v1/error`, qui lance une
`MyInternalError` si la réponse est une erreur serveur (5xx), et se termine sans erreur sur un succès (2xx).

<details>
<summary>Indice</summary>

Voir la slide [« WebClient : erreurs »](https://zomzog.fr/iut-spring-kotlin/c3/#/web-client-errors).

Astuce : comme à l'exo 12, `toBodilessEntity()` (puis `block()`) plutôt que la syntaxe complète du cours.

</details>

La classe de test Exo17 de WebClientServiceTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.WebClientServiceTest$Exo17'
```

## Bonus

Les bonus sont optionnels : aucun exo n'en dépend. Chacun indique son module et l'exo après lequel le faire.

### Bonus 0 - RestClient : retry

À faire dans le module `exo8`, après l'exo 12.

Écrire `flakyHello()` de `RestClientService` : un appel GET à `/api/v1/flaky`, qui renvoie le `HelloDto` reçu.
Ce web-service est instable : il répond parfois 503 (Service Unavailable).

- Sur une erreur serveur (5xx), réessayer jusqu'à 3 fois (4 appels au plus), avec 100 ms d'attente entre deux essais.
- Sur une erreur client (4xx), ne pas réessayer : la requête est fausse, la renvoyer ne changera rien.
- Quand les 3 nouveaux essais échouent, l'erreur du dernier appel est relancée.

<details>
<summary>Indice</summary>

Voir la slide [« RestClient : retry »](https://zomzog.fr/iut-spring-kotlin/c3/#/rest-client-retry).

</details>

La classe de test Bonus0 de RestClientServiceTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.RestClientServiceTest$Bonus0'
```

### Bonus 1 - WebClient : retry et timeout

À faire dans le module `exo8`, après l'exo 17 (et de préférence après le bonus 0).

Écrire `flakyHello()` de `WebClientService` : un appel GET à `/api/v1/flaky`, avec les mêmes règles qu'au bonus 0
(jusqu'à 3 nouveaux essais sur un 5xx, 100 ms d'attente au moins, aucun nouvel essai sur un 4xx).
Quand les essais sont épuisés, c'est l'erreur du dernier appel qui doit être relancée.

Écrire `slowHello()` : un appel GET à `/api/v1/slow`, qui abandonne si la réponse met plus de 500 ms à arriver.

<details>
<summary>Indice</summary>

Voir la slide [« WebClient : timeout et retry »](https://zomzog.fr/iut-spring-kotlin/c3/#/web-client-resilience).

</details>

La classe de test Bonus1 de WebClientServiceTest doit passer sans y apporter de modifications.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.WebClientServiceTest$Bonus1'
```

### Bonus 2 - HTTP Interface

À faire dans le module `exo8`, après l'exo 11.

Créer l'interface `HelloApi`, dans le package `iut.nantes.exo8.client`, avec deux fonctions :

- `fun hello(name: String): HelloDto` : un appel GET à `/api/v1/hello`, avec `name` en paramètre de requête ;
- `fun noHello(hello: HelloDto): HelloDto` : un appel POST à `/api/v1/noHello`, avec `hello` en `body`.

Dans `HttpClientConfig`, déclarer un bean `HelloApi`, construit à partir du bean `RestClient` de l'exo 8 :
il reprend son URL de base et son header `X-API-KEY`.

<details>
<summary>Indice</summary>

Voir les slides
[« Http Interface »](https://zomzog.fr/iut-spring-kotlin/c3/#/http-interface),
[« Interface -> Bean »](https://zomzog.fr/iut-spring-kotlin/c3/#/http-interface-bean) et, pour aller plus loin,
[« Http Interface : @ImportHttpServices »](https://zomzog.fr/iut-spring-kotlin/c3/#/import-http-services).

</details>

Ouvrir `src/test/kotlin/iut/nantes/exo8/client/HelloApiTest.kt` et décommenter tout le fichier (sélectionner tout, puis
`Ctrl+/`) : ce test doit passer.

```bash
./gradlew :exo8:test --tests 'iut.nantes.exo8.client.HelloApiTest'
```
