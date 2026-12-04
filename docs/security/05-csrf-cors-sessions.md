# 05. CSRF et CORS

## 5.1. CSRF (Cross-Site Request Forgery)

CSRF est une attaque qui consiste à utiliser la session authentifiée d'un utilisateur pour envoyer des requêtes à son insu.

**Exemple :** un utilisateur connecté à une application bancaire visite un site malveillant. Ce site tente d'envoyer une requête vers l'application bancaire. Le navigateur peut automatiquement envoyer le cookie de session avec cette requête.

### Protection avec CsrfFilter

`CsrfFilter` est un filtre Spring Security qui vérifie la présence et la validité du token CSRF dans les requêtes sensibles (`POST`, `PUT`, `PATCH`, `DELETE`).

**Fonctionnement :**
1. Le serveur génère un token CSRF.
2. Le client reçoit et conserve ce token.
3. Le client l'envoie avec les requêtes sensibles.
4. Spring Security vérifie le token avant d'autoriser la requête.

### Synchronizer Token Pattern

Le Synchronizer Token Pattern consiste à générer un token unique côté serveur et à l'associer à la session de l'utilisateur.

Le client doit envoyer ce token avec chaque requête sensible. Le serveur le vérifie pour s'assurer que la requête est légitime.

### CSRF dans une API REST

Pour une API REST utilisant une authentification Stateless avec un token transmis dans le header `Authorization`, CSRF peut généralement être désactivé.

```java
http
    .csrf(csrf -> csrf.disable())
    .sessionManagement(session ->
        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
    );
```

**Attention :** si l'authentification utilise des cookies envoyés automatiquement par le navigateur, la protection CSRF peut rester nécessaire.

## 5.2. CORS (Cross-Origin Resource Sharing)

CORS est un mécanisme qui permet au serveur de contrôler les origines autorisées à accéder à ses ressources depuis un navigateur.

### Same-Origin Policy

La Same-Origin Policy est une règle de sécurité des navigateurs qui bloque par défaut les requêtes entre différentes origines (protocole, domaine ou port).

CORS permet au serveur d'autoriser explicitement certaines origines.

### Fonctionnement de CORS

Une origine est composée de trois éléments :
- Le protocole : HTTP ou HTTPS.
- Le domaine : `localhost`.
- Le port : `4200`, `8080`, etc.

**Exemple :**
- Frontend Angular : `http://localhost:4200`
- Backend Spring Boot : `http://localhost:8080`

Ces deux applications ont des origines différentes. Le backend doit donc autoriser l'origine Angular.

Le navigateur envoie le header `Origin` :

```http
Origin: http://localhost:4200
```

Le serveur répond avec :

```http
Access-Control-Allow-Origin: http://localhost:4200
```

Certaines requêtes nécessitent une vérification préalable appelée **Preflight**, réalisée avec la méthode HTTP `OPTIONS`.

### Configuration avec Spring Security

`CorsConfigurationSource` permet de définir les origines, méthodes et headers autorisés.

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();

    config.setAllowedOrigins(List.of("http://localhost:4200"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", config);
    return source;
}
```

Activation :

```java
http.cors(cors ->
    cors.configurationSource(corsConfigurationSource())
);
```

**Important :** CORS est appliqué par les navigateurs. Il ne remplace pas l'authentification ni l'autorisation du backend.

---

# 06. Gestion des sessions

## 6.1. Fonctionnement de HttpSession

`HttpSession` permet de conserver des informations concernant un utilisateur entre plusieurs requêtes HTTP.

HTTP étant Stateless, chaque requête est indépendante. La session permet donc de maintenir l'état de l'utilisateur.

Le serveur crée une session et transmet généralement son identifiant au navigateur dans un cookie appelé `JSESSIONID`.

```http
Set-Cookie: JSESSIONID=ABC123; HttpOnly
```

Le navigateur renvoie ensuite ce cookie avec ses prochaines requêtes.

## 6.2. Sécurité du cookie JSESSIONID

Les principaux attributs de sécurité sont :

| Attribut | Rôle |
|---|---|
| `HttpOnly` | Empêche JavaScript d'accéder au cookie. |
| `Secure` | Autorise l'envoi du cookie uniquement en HTTPS. |
| `SameSite` | Contrôle l'envoi du cookie dans les requêtes cross-site. |

Ces attributs contribuent à protéger les cookies contre certains risques de sécurité.

## 6.3. Session Fixation

La Session Fixation est une attaque dans laquelle un attaquant tente de faire utiliser à une victime un identifiant de session qu'il connaît déjà.

Si cet identifiant n'est pas renouvelé après l'authentification, l'attaquant pourrait tenter de réutiliser la session.

Spring Security propose plusieurs stratégies de protection :

| Stratégie | Rôle |
|---|---|
| `changeSessionId()` | Change l'identifiant de session. |
| `newSession()` | Crée une nouvelle session. |
| `migrateSession()` | Crée une nouvelle session et conserve les anciens attributs. |

Exemple :

```java
http.sessionManagement(session ->
    session.sessionFixation(fixation ->
        fixation.changeSessionId()
    )
);
```

## 6.4. Remember-Me et Logout

**Remember-Me** permet de reconnaître un utilisateur lors de ses prochaines visites grâce à un cookie persistant.

```java
http.rememberMe(remember ->
        remember
        .key("uniqueAndSecretKey")
        .tokenValiditySeconds(86400)
);
```

**Logout** permet à l'utilisateur de terminer sa session authentifiée.

Spring Security peut invalider la session et supprimer le contexte de sécurité.

```java
http.logout(logout ->
        logout
        .invalidateHttpSession(true)
        .clearAuthentication(true)
        .deleteCookies("JSESSIONID")
);
```

## 6.5. Différence entre STATEFUL et STATELESS

Spring Security permet deux approches principales de gestion de l'authentification.

| Critère | Stateful | Stateless |
|---|---|---|
| Session HTTP | Utilisée | Non utilisée pour l'authentification |
| Authentification | Basée sur une session | Basée généralement sur un token |
| Identifiant | Cookie `JSESSIONID` | Header `Authorization` |
| État serveur | Session conservée | Pas de session d'authentification |
| Utilisation | Applications web avec sessions | API REST |

**Configuration Stateful :**

```java
http.sessionManagement(session ->
        session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
);
```

**Configuration Stateless :**

```java
http.sessionManagement(session ->
        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
);
```

## Conclusion

- **CSRF :** protège contre les requêtes malveillantes utilisant la session d'un utilisateur.
- **CORS :** contrôle les origines autorisées à accéder aux ressources depuis un navigateur.
- **HttpSession :** conserve l'état d'un utilisateur entre plusieurs requêtes.
- **Cookies :** permettent d'identifier une session et doivent être sécurisés.
- **STATEFUL / STATELESS :** représentent deux approches différentes de gestion de l'authentification.