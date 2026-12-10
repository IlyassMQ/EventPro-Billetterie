# 03 – Configuration de Spring Security

## 3.1. Configuration moderne de Spring Security

Spring Security 6 utilise une configuration basée sur des beans Spring et une API appelée **DSL Lambda**.

Cette approche permet de définir les règles de sécurité, les mécanismes d'authentification et les autorisations applicables aux requêtes HTTP.

Contrairement à l'ancienne configuration basée sur `WebSecurityConfigurerAdapter`, la configuration moderne utilise principalement des beans `SecurityFilterChain`.

Les principaux composants utilisés sont `SecurityFilterChain`, `HttpSecurity` et le DSL Lambda.

### 1. SecurityFilterChain

- **Définition :** Interface qui représente une chaîne de filtres de sécurité appliqués aux requêtes HTTP.
- **Fonctionnement :** Elle contient les filtres nécessaires pour appliquer les mécanismes de sécurité configurés. Lorsqu'une requête arrive, Spring Security sélectionne la chaîne correspondante et exécute ses filtres.
- **Responsabilité :** Définir comment les requêtes HTTP doivent être sécurisées, notamment pour l'authentification et l'autorisation.

Une application peut déclarer plusieurs beans `SecurityFilterChain` afin d'appliquer différentes règles selon les requêtes. Chaque chaîne peut ainsi posséder sa propre configuration de sécurité.

### 2. HttpSecurity

- **Définition :** Objet fourni par Spring Security qui permet de configurer les mécanismes de sécurité HTTP.
- **Fonctionnement :** Il fournit plusieurs méthodes permettant de configurer les règles d'autorisation, l'authentification, CSRF, CORS, les sessions et la gestion des exceptions.
- **Responsabilité :** Construire la configuration de sécurité qui sera utilisée pour créer une `SecurityFilterChain`.

`HttpSecurity` constitue donc le point central de configuration. Il permet de regrouper les différentes règles de sécurité dans une seule configuration.

### 3. DSL Lambda

- **Définition :** Style de configuration moderne basé sur des expressions Lambda Java.
- **Fonctionnement :** Il permet de configurer les mécanismes de sécurité avec une syntaxe plus claire et structurée. Chaque Lambda reçoit un objet de configuration permettant de définir les paramètres du mécanisme concerné.
- **Responsabilité :** Simplifier la configuration et améliorer sa lisibilité.

**Exemple de configuration :**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
```

**Explication :**

- `@Configuration` : indique que la classe contient une configuration Spring.
- `@EnableWebSecurity` : active l'intégration de Spring Security.
- `@Bean` : déclare un composant géré par Spring.
- `SecurityFilterChain` : représente la chaîne de filtres configurée.
- `HttpSecurity` : permet de définir les règles de sécurité.
- `auth -> auth` : expression Lambda permettant de configurer les règles d'autorisation.
- `anyRequest().authenticated()` : exige une authentification pour toutes les requêtes.
- `http.build()` : construit la chaîne de filtres à partir de la configuration définie.

---

## 3.2. authorizeHttpRequests()

- **Définition :** Méthode de `HttpSecurity` qui permet de configurer les règles d'autorisation des requêtes HTTP.
- **Fonctionnement :** Elle permet de définir quelles requêtes sont accessibles selon l'état d'authentification ou les authorities de l'utilisateur. Pour chaque requête, Spring Security vérifie la règle correspondante avant d'autoriser ou de refuser l'accès.
- **Responsabilité :** Contrôler l'accès aux endpoints de l'application et protéger les ressources selon les droits des utilisateurs.

Principales méthodes utilisées :

| Méthode | Fonctionnement |
|---|---|
| `permitAll()` | Autorise l'accès à tous les utilisateurs, même non authentifiés. |
| `authenticated()` | Exige que l'utilisateur soit authentifié. |
| `hasRole()` | Vérifie si l'utilisateur possède un rôle précis. |
| `hasAnyRole()` | Vérifie si l'utilisateur possède au moins un des rôles indiqués. |
| `hasAuthority()` | Vérifie la présence d'une authority précise. |
| `denyAll()` | Refuse l'accès à tous les utilisateurs. |

**Exemple de configuration :**

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/public/**").permitAll()
    .requestMatchers("/admin/**").hasRole("ADMIN")
    .requestMatchers("/user/**").authenticated()
    .anyRequest().denyAll()
)
```

**Explication :**

- `/public/**` : les endpoints correspondants sont accessibles à tous.
- `/admin/**` : l'accès est réservé aux utilisateurs possédant le rôle ADMIN.
- `/user/**` : les utilisateurs doivent être authentifiés pour accéder à ces endpoints.
- `anyRequest().denyAll()` : toutes les autres requêtes sont refusées.

**Remarque :** L'ordre des règles est important. Spring Security applique la première règle correspondante. Il faut donc placer les règles les plus spécifiques avant les règles générales.

---

## 3.3. requestMatchers()

- **Définition :** Méthode permettant de sélectionner les requêtes HTTP auxquelles une règle de sécurité doit s'appliquer.
- **Fonctionnement :** Elle permet de cibler des URL et éventuellement de préciser les méthodes HTTP concernées, comme GET, POST, PUT ou DELETE.
- **Responsabilité :** Définir précisément les endpoints soumis aux règles d'autorisation.

`requestMatchers()` permet donc de différencier les autorisations selon le chemin demandé et le type d'opération effectuée.

**Exemple :**

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/public/**").permitAll()
    .requestMatchers(HttpMethod.GET, "/articles/**")
        .authenticated()
    .requestMatchers(HttpMethod.POST, "/articles/**")
        .hasRole("ADMIN")
    .anyRequest().authenticated()
)
```

Dans cet exemple :

- Les endpoints `/public/**` sont accessibles à tous.
- Les requêtes GET vers `/articles/**` nécessitent une authentification.
- Les requêtes POST vers `/articles/**` nécessitent le rôle ADMIN.
- Les autres requêtes nécessitent une authentification.

**Remarque :** `requestMatchers()` peut utiliser des motifs d'URL et des méthodes HTTP pour cibler les requêtes. Cela permet d'appliquer des règles différentes à un même endpoint selon l'opération demandée.

---

## 3.4. csrf()

### Cross-Site Request Forgery (CSRF)

- **Définition :** Mécanisme de protection contre les requêtes malveillantes envoyées à l'insu d'un utilisateur authentifié.
- **Fonctionnement :** Spring Security utilise généralement un token CSRF pour vérifier que les requêtes concernées proviennent d'une interaction légitime. Le serveur compare le token reçu avec celui attendu.
- **Responsabilité :** Empêcher un site externe de déclencher des actions non autorisées en utilisant la session d'un utilisateur.

Cette protection est particulièrement importante lorsque l'application utilise une authentification basée sur les sessions et les cookies, car le navigateur peut envoyer automatiquement les cookies avec les requêtes.

### Configuration

**Activer la protection CSRF :**

```java
http
    .csrf(Customizer.withDefaults());
```

Cette configuration active la protection CSRF avec les paramètres par défaut de Spring Security.

**Désactiver la protection CSRF :**

```java
http
    .csrf(csrf -> csrf.disable());
```

Cette configuration désactive la vérification des tokens CSRF pour les requêtes.

**Personnaliser la configuration CSRF :**

```java
http
    .csrf(csrf -> csrf
        .ignoringRequestMatchers("/api/public/**")
    );
```

Cette configuration permet d'exclure certains endpoints de la protection CSRF tout en la conservant pour les autres requêtes.

### Quand désactiver CSRF ?

La désactivation peut être envisagée pour une API REST Stateless qui utilise un mécanisme d'authentification ne reposant pas sur des cookies automatiquement envoyés par le navigateur.

Dans ce cas, le client transmet généralement son token dans le header `Authorization`.

Cependant, CSRF reste important lorsque l'application utilise des sessions ou des cookies d'authentification, car le navigateur les transmet automatiquement dans certaines requêtes.

**Remarque :** Désactiver CSRF sans analyser le mécanisme d'authentification peut exposer l'application aux attaques CSRF.

---

## 3.5. cors()

### Cross-Origin Resource Sharing (CORS)

- **Définition :** Mécanisme de sécurité des navigateurs qui contrôle les requêtes HTTP effectuées depuis une origine différente de celle du serveur.
- **Fonctionnement :** Le serveur indique quelles origines, méthodes HTTP et en-têtes sont autorisés à accéder à ses ressources.
- **Responsabilité :** Contrôler les échanges entre une application frontend et une API hébergée sur des origines différentes.

CORS est notamment utilisé lorsqu'une application frontend et son backend fonctionnent sur des domaines ou des ports différents.

### Configuration

**Activer CORS dans Spring Security :**

```java
http
    .cors(Customizer.withDefaults());
```

Cette configuration permet à Spring Security d'utiliser une configuration CORS disponible dans le contexte Spring.

**Exemple de configuration CORS :**

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration configuration = new CorsConfiguration();

    configuration.setAllowedOrigins(
        List.of("http://localhost:4200")
    );

    configuration.setAllowedMethods(
        List.of("GET", "POST", "PUT", "DELETE")
    );

    configuration.setAllowedHeaders(
        List.of("Authorization", "Content-Type")
    );

    configuration.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", configuration);

    return source;
}
```

Dans cet exemple, le backend autorise le frontend Angular exécuté sur `http://localhost:4200` à effectuer certaines requêtes HTTP.

### Principaux paramètres

| Paramètre | Rôle |
|---|---|
| `allowedOrigins` | Définit les origines autorisées. |
| `allowedMethods` | Définit les méthodes HTTP autorisées. |
| `allowedHeaders` | Définit les en-têtes HTTP autorisés. |
| `exposedHeaders` | Définit les en-têtes accessibles au frontend. |
| `allowCredentials` | Autorise l'envoi des credentials, notamment les cookies. |
| `maxAge` | Définit la durée de mise en cache des réponses Preflight. |

**Remarque :** Lorsque `allowCredentials` est activé, il faut définir des origines autorisées explicitement. L'utilisation de `*` comme origine autorisée n'est pas compatible avec les requêtes CORS utilisant des credentials.

---

## 3.6. sessionManagement()

- **Définition :** Méthode qui permet de configurer la gestion des sessions HTTP dans Spring Security.
- **Fonctionnement :** Elle définit comment les sessions sont créées, utilisées et contrôlées pendant l'authentification.
- **Responsabilité :** Gérer le comportement des sessions et empêcher certaines attaques liées aux sessions.

Cette configuration permet notamment de choisir si Spring Security doit créer une session HTTP ou conserver les informations d'authentification dans une session existante.

### Principales stratégies de session

| Stratégie | Fonctionnement |
|---|---|
| `ALWAYS` | Une session HTTP est toujours créée. |
| `IF_REQUIRED` | Une session est créée uniquement si nécessaire. |
| `NEVER` | Spring Security ne crée pas de session, mais peut utiliser une session existante. |
| `STATELESS` | Spring Security ne crée pas et n'utilise pas de session HTTP pour conserver le contexte de sécurité. |

### Configuration

**Configuration classique :**

```java
http
    .sessionManagement(session -> session
        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
    );
```

Cette configuration permet à Spring Security de créer une session uniquement lorsqu'elle est nécessaire.

**Configuration Stateless :**

```java
http
    .sessionManagement(session -> session
        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
    );
```

Cette configuration indique que l'authentification ne doit pas être conservée dans une session HTTP.

**Explication :**

- `IF_REQUIRED` : crée une session uniquement lorsqu'elle est nécessaire.
- `STATELESS` : ne conserve pas l'authentification dans une session HTTP.

**Remarque :** Le mode STATELESS est fréquemment utilisé avec les API REST qui utilisent des mécanismes d'authentification sans session, comme les tokens JWT.

---

## 3.7. httpBasic()

- **Définition :** Méthode qui active le mécanisme d'authentification HTTP Basic.
- **Fonctionnement :** Le client transmet son username et son password dans l'en-tête HTTP `Authorization`, encodés en Base64. Le serveur récupère ces informations et les utilise pour authentifier l'utilisateur.
- **Responsabilité :** Permettre une authentification simple basée sur les identifiants HTTP.

### Format de l'en-tête HTTP

```http
Authorization: Basic dXNlcjpwYXNzd29yZA==
```

La valeur après `Basic` représente les identifiants encodés en Base64, généralement sous la forme `username:password`.

À chaque requête nécessitant une authentification, le client transmet cet en-tête HTTP.

### Configuration

```java
http
    .httpBasic(Customizer.withDefaults());
```

Cette configuration active HTTP Basic avec les paramètres par défaut de Spring Security.

### Personnalisation

```java
http
    .httpBasic(basic -> basic
        .realmName("Application")
    );
```

`realmName()` permet de définir le nom du domaine de sécurité associé à l'authentification HTTP Basic.

**Remarque :** Base64 n'est pas un chiffrement. Les identifiants peuvent être décodés facilement. HTTPS est indispensable pour protéger les identifiants pendant leur transmission.

---

## 3.8. exceptionHandling()

- **Définition :** Méthode qui permet de personnaliser la gestion des exceptions liées à la sécurité.
- **Fonctionnement :** Elle définit le comportement de Spring Security lorsqu'un utilisateur n'est pas authentifié ou ne possède pas les autorisations nécessaires.
- **Responsabilité :** Gérer les réponses liées aux échecs d'authentification et aux refus d'accès.

Cette configuration permet notamment de retourner des réponses HTTP adaptées au problème rencontré par le client.

### Principales exceptions

| Exception | Signification |
|---|---|
| `AuthenticationException` | Une erreur survient pendant le processus d'authentification. |
| `AccessDeniedException` | Un utilisateur ne possède pas les autorisations nécessaires. |

### Configuration

```java
http
    .exceptionHandling(exception -> exception
        .authenticationEntryPoint(
            (request, response, authException) ->
                response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED
                )
        )
        .accessDeniedHandler(
            (request, response, accessDeniedException) ->
                response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
                )
        )
    );
```

### Les deux principaux mécanismes

- **AuthenticationEntryPoint :** Intervient lorsqu'une authentification est nécessaire ou échoue. Il permet notamment de retourner une réponse HTTP 401 pour indiquer que l'utilisateur doit s'authentifier.

- **AccessDeniedHandler :** Intervient lorsqu'un utilisateur authentifié tente d'accéder à une ressource sans disposer des autorisations nécessaires. Il permet notamment de retourner une réponse HTTP 403.

La différence est donc que le code 401 concerne l'authentification, tandis que le code 403 concerne les autorisations.

---

## 3.9. Exemple de configuration complète

Voici un exemple regroupant les principaux mécanismes étudiés dans ce chapitre.

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(Customizer.withDefaults())

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )

            .httpBasic(Customizer.withDefaults())

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(
                        HttpStatus.UNAUTHORIZED
                    )
                )
            );

        return http.build();
    }
}
```

**Remarque :** Cet exemple est une configuration illustrative. La désactivation de CSRF, le mode Stateless et HTTP Basic doivent être choisis en fonction de l'architecture et du mécanisme d'authentification réellement utilisés.

---

## Conclusion générale

La configuration moderne de Spring Security repose sur `SecurityFilterChain` et `HttpSecurity`, qui permettent de définir les mécanismes de sécurité d'une application.

Les principaux mécanismes étudiés sont :

- **authorizeHttpRequests() :** Définit les règles d'autorisation.
- **requestMatchers() :** Sélectionne les requêtes concernées par les règles.
- **csrf() :** Configure la protection contre les attaques CSRF.
- **cors() :** Contrôle les échanges entre différentes origines.
- **sessionManagement() :** Configure la gestion des sessions HTTP.
- **httpBasic() :** Active l'authentification HTTP Basic.
- **exceptionHandling() :** Personnalise la gestion des erreurs de sécurité.

La maîtrise de ces mécanismes permet de configurer une application Spring Security de manière adaptée à ses besoins de sécurité.