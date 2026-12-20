# e-Banking application backend

Ce fichier est destiné à résumer l'ensemble des éléments d'apprentissage présent dans ce projet.

## Getting Started

![Capture d'écran 2025-09-08 221840.png](./src/main/resources/Capture%20d'écran%202025-09-08%20221840.png)

## Mapping d'une relation d'héritage

Dans le diagramme, on a une relation d'héritage entre `BankAccount` et les deux class `CurrentAccount` et `SavingAccount`.

L'héritage se fait côté JAVA.
Côté SGBD, l'héritage n'existe pas, et pour le mapping d'une relation d'héritage, JPA nous donne 3 choix différents, qui sont les suivants.

Les 3 stratégies :

* Single Table
* Table per class
* Joined Table

- `Single Table` est suffisant pour la plupart des cas.

- Dès lors que qu'on a plus de colonne `null` que de colonnes renseignées, `Table per class` devient la stratégie appropriée.

- `Joined Table` créé 3 tables, et créé des jointures à chaque invocation, ce qui peut etre coûteux.

### Les Annotations JPA :

`@Inheritence()` : Concerne la classe parent

On lui renseigne la stratégie choisie.

```java
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public class BankAccount {}
```

`@DiscriminitatorColomn()` : Concerne la colone de la classe parent

Dans le cas d'une stratégie `SINGLE TABLE`,
On renseigne ensuite le nom et la taille de la colonne qui va permettre de discriminer les classes dérivées.

```java
@DiscriminatorColumn(name = "TYPE",length = 4)
public class BankAccount {}
```

`@DiscriminatorValue()` : Concerne la/les classe dérivée

Toujours dans le cas de la stratégie `SINGLE TABLE`,
On renseigne dans la classe dérivée, la valeur que celle ci doit prendre dans la table.

```java
@DiscriminatorValue("SA") // Dans la colonne TYPE, la valeur sera "SA"
public class SavingAccount extends BankAccount { }
```

### Annotation `mappedBy`

Dans une relation bidirectionnelle (ici OneToMany), si on ne renseigne pas mappedBy, JPA va créer deux foreign keys,
alors qu'une seule FK est necessaire pour représenter la relation.
```java
public class Customer {
    ...
    @OneToMany(mappedBy = "customer")
    private List<BankAccount> bankAccounts;
}
```

## Enregistrer un enumerateur en base de données


Par défault, un énumérateur devient un chiffre en base de données :

| Status |
|:------:|
|   0    |
|   1    |
|   0    |

Pour persister une valeur (string), il faut utiliser l'annotation `@Enumerated()` :

```java
@Enumerated(EnumType.STRING)
private AccountStatus status;
```

Résultat en base de données :


|    Status    |
|:------------:|
|   CREATED    |
|  ACTIVATED   |
|   CREATED    |

## Les logs

## Gestion des erreurs

Erreurs surveillées
Try catch et signature

## Les boucles infinies (dans les relations bi-directionnelles)

Dans un controller, si on envoie une donné ayant une relation bi-directionnelle (ex: one to many),
On va se retrouver avec une erreur étant donné que `jackson` va sérialiser cette relation en une boucle infinie.

Solutions à ce problème :

```java
import com.fasterxml.jackson.annotation.JsonProperty;

@OneToMany(mappedBy = "customer")
@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
private List<BankAccount> bankAccounts;
```

Néanmoins, la solution la plus viable restent le `DTO` :

L'idée est de transformer une `Entité` à un `DTO`, et de laisser les entitées dans le serveur seulement.

## Streams

`.stream()` & `.collect()`

```java
public List<CustomerDTO> listCustomer() {
    List<Customer> customers = customerRepository.findAll();
    List<CustomerDTO> customersDTO = customers
            .stream().map(customer -> customerMapper.toDto(customer))
            .collect(Collectors.toList());
    return customersDTO;
}
```

## Validateurs & DTO

Les DTO permettent de gérer la validation des données :

```java
public class CustomerDTO {
    @NotNull(message = "Name cannot be null")
    @Size(min = 2, message = "Name must have at least 2 characters")
    private String name;
}
```

Installer `<artifactId>spring-boot-starter-validation</artifactId>`

Mettre en place l'annotation `@Valid` dans le controller :

```java
@PostMapping
public CustomerDTO saveCustomer(@Valid @RequestBody CustomerDTO dto) {}
```

On peut aussi créer un validateur personnalisé.

## Tests


|               Élément               |                	Utilisation principale             |
|:-----------------------------------:|:------------------------------------------------------:|
|           @SpringBootTest           |      	Test d’intégration global (pas pour TU pur)      |
|             @WebMvcTest             |     	Test unitaire du contrôleur (mock du service)    |
|              @MockBean              |      	Injection d’un mock dans le contexte Spring      |
| @ExtendWith(MockitoExtension.class) |      	Pour les tests unitaires purs avec Mockito       |
|        @Mock / @InjectMocks         |     	Pour mocker les dépendances dans les services    |
|      MockMvc	                       |   Pour simuler des requêtes HTTP vers le contrôleur    |

[Pour une introduction à J UNIT](https://github.com/iliasse-e/j-unit)

[Pour une introduction à Mockito](https://github.com/iliasse-e/mockito)

Lancer un fichier de test :

```bash
mvn -Dtest=CustomerRepositoryTest test
```

Lancer une seule méthode de test :

```bash
mvn -Dtest=CustomerRepositoryTest#shouldSaveCustomer test
```

### AssertJ

[AssertJ](https://assertj.github.io/doc/) est une bibliothèque Java dédiée aux assertions dans les tests unitaires.
Elle offre une syntaxe fluide, lisible et expressive, bien plus agréable que les assertions classiques de JUnit.

```java
import static org.assertj.core.api.Assertions.*;
```

Avec JUnit classique :

```java
assertEquals("Hello", message);
```

Avec AssertJ classique :

```java
assertThat(actual)
    .isEqualTo(expected)       // égalité
    .isNotEqualTo(unexpected)  // inégalité
    .isNull()                  // null
    .isNotNull()               // non null
    .isInstanceOf(Class.class) // type
    .isSameAs(obj)             // même référence
    .isNotSameAs(obj);         // référence différente
```

Assertion sur les collections :

```java
List<String> names = List.of("Alice", "Bob", "Charlie");

assertThat(names)
    .isNotEmpty()
    .hasSize(3)
    .contains("Alice", "Bob")
    .doesNotContain("David")
    .allMatch(name -> name.length() > 2);

```

Assertion sur les exceptions :

```java
assertThatThrownBy(() -> {
    throw new IllegalArgumentException("Bad argument");
})
    .isInstanceOf(IllegalArgumentException.class)
    .hasMessageContaining("Bad");
```

On peut aussi tester des chaînes de caractères, des nombres, maps, objets.

Voir la documentation.

Intégration dans Spring boot

```java
List<Customer> result = customerRepository.findByName("ass");

assertThat(result)
    .isNotEmpty()
    .extracting(Customer::getName)
    .contains("Yassine");
```

### Tester un Service

```java
@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private CustomerMapperImpl customerMapper;

  @InjectMocks
  private CustomerServiceImpl customerService;
```

### Tester un Repository

#### Test unitaire (TU)

*Objectif* : tester une méthode isolée, sans dépendance réelle.

*Outils* : Mockito pour simuler le repository, JUnit 5 pour orchestrer, AssertJ pour valider.

```java
@ExtendWith(MockitoExtension.class) 
class CustomerRepositoryUnitTest { 
    @Mock 
    private CustomerRepository customerRepository;
```

#### Test d’intégration

*Objectif* : vérifier que le repository fonctionne réellement avec une base de données.

*Outils* : Spring Boot Test avec ``@DataJpaTest``, base embarquée (H2) ou Testcontainers.

```java
@DataJpaTest 
@TestPropertySource("classpath:application-test.properties")
public class CustomerRepositoryTest {

  @Autowired
  private CustomerRepository customerRepository;
```

##### ``@DataJpaTest``
*But* : lancer un contexte Spring minimal pour tester la couche JPA.

*Comportement* :
Configure uniquement les beans liés à JPA (repositories, EntityManager, etc.).

Utilise par défaut une base H2 en mémoire (sauf si tu précises une autre datasource).

Applique automatiquement ``@Transactional`` → chaque test est rollbacké après exécution.


###### ``@TestPropertySource``
*But* : charger un fichier de configuration spécifique aux tests.

Utile pour :
- Définir une datasource différente (Postgres, MySQL, etc.).
- Configurer des propriétés spécifiques (dialecte Hibernate, logging SQL, etc.).

##### ``@AutoConfigureTestDatabase``
*But* : contrôler la base utilisée pendant les tests.

*Options* :

``replace`` = ``AutoConfigureTestDatabase.Replace.NONE`` → utilise la vraie base définie dans application-test.properties.

Par défaut, Spring remplace par une base embarquée (H2).


##### ``@Transactionnal``

Déjà inclus dans @DataJpaTest.

Chaque test est exécuté dans une transaction rollbackée automatiquement → base propre à chaque test.

Tu peux l’ajouter manuellement si besoin dans d’autres contextes

##### Le fichier application-test.properties

On peut utiliser une base H2 en mémoire (comme dans l'exemple "./src/test/resources/application-test.properties") ou bien utiliser une vraie base de données (ici postgresql) :

```bash
spring.datasource.url=jdbc:postgresql://localhost:5432/testdb
spring.datasource.username=test
spring.datasource.password=test
spring.jpa.hibernate.ddl-auto=update
```

### Tester un Controller

`@WebMvcTest(ControllerClass.class)` Lance un contexte Spring minimal pour tester uniquement la couche web (controller + MVC).

`@MockBean` Permet de mocker les dépendances du controller (services).

``MockMvc`` Outil pour simuler des requêtes HTTP (GET, POST, etc.) et vérifier les réponses.

- Simuler les requêtes.

```java
mockMvc.perform(get("/customers/1"))
```

- Check statut HTTP

```java
mockMvc.perform(get("/customers/1")) 
    .andExpect(status().isOk()); // 200
```

- Check contenu JSON

```java
mockMvc.perform(get("/customers/1"))
    .andExpect(jsonPath("$.name").value("Hassan"))
    .andExpect(jsonPath("$.age").value(30));
```

- Check header

```java
mockMvc.perform(post("/customers")
    .contentType(MediaType.APPLICATION_JSON)
    .content("{\"name\":\"Nassim\"}"))
    .andExpect(status().isCreated())
    .andExpect(header().string("Location", "/customers/1"));
```

- Vérification des appels au service

```java
verify(customerService).getCustomer(1L);
```

## Amélioration de l'application

Amélioration de l'application conformément au cour sur le dépot : [Java interview review](https://github.com/iliasse-e/java-interview-review)

### Pagination

Remplacer les ``List`` par `Pageable` et `Page<T>`.


### Résolution du piège N+1

Ajout du ``@EntityGraph`` pour éviter les requêtes SQL multiples.

### Gestion des cascades lors de la suppression d'un compte/utilisateur
```java
@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
```

### Gestion des erreurs


## Implémentation de Spring Security

Cette section retrace la mise en place progressive de la sécurité sur l'API **e-banking** avec **Spring Security 6** en architecture **stateless** (sans session HTTP côté serveur), avant la migration vers **Keycloak** (OAuth2 / OIDC Resource Server).

---

### Étape 1 : Ajouter `spring-boot-starter-security` dans `pom.xml`

Dès l'ajout de la dépendance et avant même d'écrire une ligne de configuration :
- **Verrouillage total par défaut :** Toutes les routes de l'application (endpoints métier, Swagger UI, etc.) sont protégées.
- **Utilisateur temporaire généré :** En l'absence de configuration utilisateur personnalisée, Spring Security génère un utilisateur `user` et affiche un mot de passe temporaire dans les logs au démarrage.
- **Comportement web par défaut :** Par défaut, Spring Security active un mode orienté application web traditionnelle (formulaire de connexion, gestion de session HTTP `JSESSIONID` et protection CSRF), à adapter pour une API REST consommée par un front Angular.

---

### Étape 2 : Écrire la `SecurityFilterChain` stateless + CORS

Pour une API REST consommée par Angular :
- Passage en mode **stateless** (`SessionCreationPolicy.STATELESS`) : aucune session HTTP n'est créée ni utilisée pour maintenir l'état d'authentification entre deux requêtes.
- **Désactivation de `csrf`** : inutile dans ce contexte d'API REST stateless sans cookie de session classique.
- **Configuration CORS globale** : permet au front Angular (`http://localhost:4200`) d'effectuer les requêtes *preflight* (`OPTIONS`) et d'envoyer les en-têtes nécessaires (notamment `Authorization` et `Content-Type`).

La configuration de la chaîne de filtres (`SecurityFilterChain`) est centralisée dans `SecurityConfiguration`.

---

### Étape 3 : Implémenter `UserDetailsService` avec des utilisateurs de test

`UserDetailsService` indique à Spring Security **comment charger un utilisateur** et exposer ses informations d'identité/droits lorsqu'une authentification par identifiants (`username` / `password`) est demandée.

#### Cycle de chargement et de vérification
1. Spring Security appelle `loadUserByUsername(username)`.
2. La méthode renvoie un objet `UserDetails` contenant :
    - le nom d'utilisateur (`username`),
    - le mot de passe **encodé** (comparé au mot de passe fourni via `PasswordEncoder` avec `BCryptPasswordEncoder`),
    - la liste des autorisations/rôles (`GrantedAuthority`, ex. `ROLE_CLIENT`, `ROLE_ADMIN`),
    - l'état du compte (`enabled`, `accountNonLocked`, `accountNonExpired`, `credentialsNonExpired`).
3. Si les identifiants sont valides, Spring Security construit un objet `Authentication` et le place dans le `SecurityContext` pour la durée de la requête.

---

### Étape 4 : Protéger les routes et contrôleurs par rôle (`hasRole` / `@PreAuthorize`)

Une fois l'identité et les autorités (`GrantedAuthority`) chargées dans le `SecurityContext`, l'accès aux ressources est restreint selon les rôles (`CLIENT`, `ADMIN`) :
- **Règles d'URL** dans `SecurityFilterChain` via `authorizeHttpRequests` (`hasRole(...)` / `hasAnyRole(...)`).
    - *Point d'attention :* `User.withUsername(...).roles("CLIENT")` préfixe automatiquement l'autorité avec `ROLE_`. `hasRole("CLIENT")` ajoute aussi `ROLE_`, tandis que `hasAuthority(...)` attend le nom exact (`ROLE_CLIENT`).
- **Sécurité au niveau des méthodes** via `@EnableMethodSecurity` sur la configuration et `@PreAuthorize(...)` directement sur les méthodes des contrôleurs ou services.
- **Codes HTTP attendus :** `401 Unauthorized` si l'utilisateur n'est pas authentifié, `403 Forbidden` s'il est authentifié mais n'a pas le rôle requis, `200`/`201` si l'accès est autorisé.

---

### Étape 5 : Passer au JWT maison (authentification Bearer stateless)

Cette étape remplace l'authentification par identifiants à chaque requête par un jeton **JWT (JSON Web Token)** signé côté serveur et transmis dans l'en-tête `Authorization: Bearer <token>`. Elle permet de maîtriser le cycle complet du jeton avant de déléguer l'émission des tokens à **Keycloak**.

#### 1. Flux d'authentification et d'utilisation du jeton
1. **Connexion (`POST /api/auth/login`) :** Le front envoie `{ "username": "...", "password": "..." }`.
2. **Vérification des identifiants :** `AuthenticationManager` délègue la vérification à `UserDetailsService` + `PasswordEncoder` (`BCrypt`).
3. **Émission du JWT (`JwtService`) :** Si l'authentification réussit, le serveur génère un jeton signé contenant notamment :
    - `sub` (*subject*) : l'identifiant / nom d'utilisateur,
    - `roles` : les rôles/autorités de l'utilisateur,
    - `iat` / `exp` : dates d'émission et d'expiration.
      Le jeton est renvoyé au client (ex. `{ "accessToken": "...", "tokenType": "Bearer" }`).
4. **Appels authentifiés (`OncePerRequestFilter`) :** À chaque requête suivante, le front envoie `Authorization: Bearer <token>`. Un filtre personnalisé (`JwtAuthenticationFilter`) intercepte la requête **avant** `UsernamePasswordAuthenticationFilter`, vérifie la signature et l'expiration du jeton, reconstruit l'`Authentication` avec ses `GrantedAuthority` et alimente le `SecurityContextHolder` pour la requête en cours.

#### 2. Composants mis en place
- **`AuthController` (`POST /api/auth/login`) :** Point d'entrée d'authentification qui déclenche `AuthenticationManager` et retourne le JWT.
- **`JwtService` :** Centralise la signature, la validation et l'extraction des claims (`sub`, `roles`, `exp`) à partir de la clé secrète.
- **`JwtAuthenticationFilter` (`OncePerRequestFilter`) :** Extrait le jeton `Bearer`, valide le token, renseigne le `SecurityContextHolder` si le token est valide, ou laisse le contexte vide / nettoyé en cas de token invalide ou expiré (ce qui mènera à un `401 Unauthorized` sur les routes protégées).
- **`SecurityConfiguration` :** Expose l'`AuthenticationManager`, autorise l'accès à `POST /api/auth/login` (en plus de `OPTIONS` et des routes Swagger/OpenAPI en dev), et enregistre `JwtAuthenticationFilter` dans la chaîne de filtres.

#### 3. Points de vigilance & transition vers Keycloak
- **Sécurité du secret et de l'expiration :** La clé de signature et la durée de vie du token (`expiration-ms`) doivent être externalisées dans la configuration (`application.yml` / variables d'environnement), jamais codées en dur en production.
- **Stateless et expiration :** Si un token est expiré ou altéré, la requête est rejetée en `401` et le front doit rediriger vers la connexion / renouveler la session.
- **Évolution vers Keycloak :** Lors de la bascule vers Keycloak, l'application Spring Boot passe en mode **OAuth2 Resource Server** : la gestion du login, la signature des JWT et la clé publique (via JWKS / `issuer-uri`) sont déléguées à Keycloak, et les rôles du token sont mappés vers les `GrantedAuthority` de Spring Security.

## Authentification avec Keycloak

Pour gérer l'authentification et les rôles via Keycloak en développement local, un fichier `docker-compose.yml` a été ajouté à la racine du projet afin de lancer Keycloak sur le port `8180` (`start-dev`). Dans la console d'administration Keycloak, un realm dédié (`ebanking-realm`) a été créé avec un client public (`ebanking-frontend`), des rôles de realm (`CLIENT`, `ADMIN`) et un utilisateur de test associé à ces rôles.

Côté serveur Spring Boot, la dépendance `spring-boot-starter-oauth2-resource-server` a été configurée avec `spring.security.oauth2.resourceserver.jwt.issuer-uri` pointant vers `http://localhost:8180/realms/ebanking-realm`. Dans la classe de configuration de sécurité, la méthode `securityFilterChain` a été modifiée pour :
- retirer le filtre maison (`JwtAuthenticationFilter`) et l'endpoint de connexion interne (`/api/auth/login`) au profit de la validation des jetons JWT émis par Keycloak ;
- conserver la politique `STATELESS`, la désactivation de `csrf`, la gestion `cors` et les règles d'accès par rôle (`/api/admin/**` et `/api/**`) ;
- activer `.oauth2ResourceServer(oauth2 -> oauth2.jwt(...))` avec un `JwtAuthenticationConverter` personnalisé qui lit `realm_access.roles` dans le JWT et préfixe chaque rôle avec `ROLE_` pour Spring Security.

## Tests d'intégration (Testcontainers + PostgreSQL)

Objectif : valider le SQL réel, la sécurité et les endpoints de bout en bout sans maintenir de mocks qui falsifient les données.

### Ce qu'on a ajouté
- **Dépendances (`pom.xml`)** : `testcontainers-bom`, `junit-jupiter`, `postgresql` (Testcontainers) et le driver JDBC PostgreSQL (`org.postgresql:postgresql`).
- **Base commune (`AbstractIntegrationTest`)** : démarre un conteneur PostgreSQL via Docker et injecte dynamiquement l'URL, les identifiants et `ddl-auto` dans Spring.
- **Tests d'intégration** : `BankAccountRepositoryIT` (`@DataJpaTest`) et `BankAccountControllerIT` (`@SpringBootTest` + `MockMvc`).
- **Ajustements applicatifs** : retrait du `CommandLineRunner` bloquant sur le slice test, ajout d'un contrôleur pour l'API et d'un `@RestControllerAdvice` pour mapper les exceptions métier en codes HTTP (ex. `404`).

### Prérequis & exécution
- **Docker Desktop** actif (daemon démarré).
- Lancer une classe de test d'intégration (ex. `BankAccountRepositoryIT` ou `BankAccountControllerIT`) depuis l'IDE ou Maven.

Contrairement à des tests d'intégration classiques appuyés sur un fichier `application-test.properties` (souvent branché sur H2 ou une base locale fixe), **Testcontainers** démarre automatiquement une véritable instance PostgreSQL isolée dans Docker le temps de l'exécution. Cette approche élimine les écarts de comportement SQL entre l'environnement de test et la production (*dialect drift*) et garantit des tests reproductibles sur n'importe quelle machine ou pipeline CI sans base préconfigurée, en contrepartie d'un temps de démarrage légèrement supérieur lié à Docker.