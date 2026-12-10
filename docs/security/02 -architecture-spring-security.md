# 02 – Architecture interne de Spring Security

## 2.1. Présentation générale

Spring Security repose sur une architecture basée sur des filtres HTTP qui interceptent les requêtes entrantes afin d'appliquer les mécanismes de sécurité.

Ces filtres permettent de :
- Vérifier l'identité des utilisateurs.
- Contrôler les autorisations.
- Gérer les erreurs liées à la sécurité.
- Protéger les ressources de l'application.

L'architecture de Spring Security est organisée autour de plusieurs composants qui collaborent pour traiter chaque requête HTTP.

---

## 2.2. Architecture des filtres

Spring Security utilise plusieurs composants pour organiser et exécuter les filtres de sécurité.

### 1. DelegatingFilterProxy

- **Définition :** Filtre Servlet qui fait le lien entre le conteneur Servlet et Spring Security.
- **Fonctionnement :** Il délègue le traitement des requêtes à un bean Spring nommé `springSecurityFilterChain`.
- **Responsabilité :** Assurer l'intégration entre l'environnement Servlet et l'architecture de sécurité Spring.

### 2. FilterChainProxy

- **Définition :** Composant central de Spring Security qui gère les chaînes de filtres de sécurité.
- **Fonctionnement :** Il sélectionne la `SecurityFilterChain` correspondant à la requête HTTP reçue.
- **Responsabilité :** Organiser et déléguer le traitement aux filtres appropriés.

### 3. SecurityFilterChain

- **Définition :** Interface qui représente une chaîne de filtres de sécurité.
- **Fonctionnement :** Elle contient les filtres qui doivent être exécutés pour traiter une requête HTTP selon les règles configurées.
- **Responsabilité :** Définir les mécanismes de sécurité applicables à une catégorie de requêtes.

### 4. BasicAuthenticationFilter

- **Définition :** Filtre responsable du traitement de l'authentification HTTP Basic.
- **Fonctionnement :** Il récupère les identifiants présents dans l'en-tête HTTP `Authorization`, puis les transmet au mécanisme d'authentification.
- **Responsabilité :** Traiter les demandes d'authentification utilisant le protocole HTTP Basic.

### 5. UsernamePasswordAuthenticationFilter

- **Définition :** Filtre responsable du traitement de l'authentification par formulaire.
- **Fonctionnement :** Il récupère le nom d'utilisateur et le mot de passe envoyés dans une requête de connexion, puis transmet les informations à l'AuthenticationManager.
- **Responsabilité :** Gérer l'authentification basée sur un formulaire de connexion.

### 6. ExceptionTranslationFilter

- **Définition :** Filtre responsable de la gestion des exceptions liées à la sécurité.
- **Fonctionnement :** Il intercepte notamment les exceptions `AuthenticationException` et `AccessDeniedException`, puis déclenche le mécanisme de gestion approprié.
- **Responsabilité :** Transformer les exceptions de sécurité en réponses adaptées, comme une demande d'authentification ou un refus d'accès.

### 7. AuthorizationFilter

- **Définition :** Filtre chargé de vérifier les autorisations nécessaires pour accéder à une ressource.
- **Fonctionnement :** Il consulte les règles d'autorisation configurées et vérifie si l'utilisateur possède les permissions nécessaires.
- **Responsabilité :** Autoriser ou refuser l'accès aux ressources protégées.

**Remarque :** Les filtres sont exécutés dans un ordre défini par Spring Security. Tous les filtres ne sont pas présents dans chaque configuration.

---

## 2.3. Architecture de l'authentification

L'authentification repose sur plusieurs composants qui collaborent pour vérifier l'identité d'un utilisateur.

### 1. Authentication

- **Définition :** Interface qui représente les informations d'authentification d'un utilisateur.
- **Fonctionnement :** Elle contient les informations d'identification, l'identité de l'utilisateur et ses authorities.
- **Responsabilité :** Représenter l'état d'authentification avant et après la vérification des identifiants.

Principales méthodes :
- `getPrincipal()` : retourne l'identité de l'utilisateur.
- `getCredentials()` : retourne les informations d'identification.
- `getAuthorities()` : retourne les rôles et permissions.
- `isAuthenticated()` : indique si l'authentification a été effectuée.

### 2. AuthenticationManager

- **Définition :** Interface principale responsable de l'authentification des utilisateurs.
- **Fonctionnement :** Elle reçoit un objet Authentication et délègue sa vérification à un AuthenticationProvider.
- **Responsabilité :** Centraliser le processus d'authentification.

### 3. ProviderManager

- **Définition :** Implémentation courante de l'interface AuthenticationManager.
- **Fonctionnement :** Il gère une liste d'AuthenticationProvider et sélectionne celui qui peut traiter la demande d'authentification.
- **Responsabilité :** Coordonner les différents fournisseurs d'authentification.

### 4. AuthenticationProvider

- **Définition :** Interface qui définit un mécanisme d'authentification.
- **Fonctionnement :** Elle vérifie les informations fournies et retourne un objet Authentication authentifié si les informations sont valides.
- **Responsabilité :** Définir comment les utilisateurs sont authentifiés selon un mécanisme particulier.

### 5. SecurityContextHolder

- **Définition :** Classe qui permet d'accéder au contexte de sécurité de l'utilisateur courant.
- **Fonctionnement :** Elle donne accès à un objet SecurityContext contenant les informations d'authentification de l'utilisateur.
- **Responsabilité :** Rendre les informations de sécurité accessibles pendant le traitement de la requête.

**Remarque :** Les composants `UserDetailsService`, `DaoAuthenticationProvider` et `PasswordEncoder` seront étudiés en détail dans le fichier `07-userdetails-providers-encoders.md`.

---

## 2.4. Gestion des rôles et authorities

### Role

- **Définition :** Un rôle représente une catégorie d'utilisateur qui regroupe plusieurs autorisations.
- **Fonctionnement :** Il permet de définir un ensemble de droits associés à une catégorie d'utilisateurs.

### GrantedAuthority

- **Définition :** Interface Spring Security qui représente une autorisation accordée à un utilisateur.
- **Fonctionnement :** Elle peut représenter un rôle ou une permission précise.
- **Responsabilité :** Représenter les droits dont dispose un utilisateur dans l'application.

### Le préfixe ROLE_

Spring Security utilise généralement le préfixe `ROLE_` pour identifier les authorities représentant des rôles.

Une convention courante consiste à distinguer :
- Le rôle : `ADMIN`.
- L'authority correspondante : `ROLE_ADMIN`.

### Comparaison entre hasRole() et hasAuthority()

| Méthode | Fonctionnement |
|---|---|
| hasRole() | Ajoute automatiquement le préfixe ROLE_ lors de la vérification du rôle. |
| hasAuthority() | Vérifie exactement l'authority fournie, sans ajouter automatiquement de préfixe. |

**Remarque :** Le préfixe utilisé par `hasRole()` peut être personnalisé dans la configuration de Spring Security.

---

## 2.5. Schéma du traitement d'une requête HTTP sécurisée

Le traitement d'une requête HTTP sécurisée passe par plusieurs composants avant d'atteindre le contrôleur.

### Schéma général

```mermaid
flowchart TD
    A["Client HTTP"] --> B["DelegatingFilterProxy"]
    B --> C["FilterChainProxy"]
    C --> D["SecurityFilterChain"]
    D --> E["Filtres Spring Security"]
    E --> F["Filtre d'authentification"]
    F --> G["Authentication"]
    G --> H["AuthenticationManager"]
    H --> I["ProviderManager"]
    I --> J["AuthenticationProvider"]
    J --> K["Vérification des identifiants"]
    K --> L{"Authentification réussie ?"}
    L -->|Non| M["Échec de l'authentification"]
    L -->|Oui| N["SecurityContextHolder"]
    N --> O["Contrôle des autorisations"]
    O --> P["AuthorizationFilter"]
    P --> Q{"Accès autorisé ?"}
    Q -->|Non| R["HTTP 403"]
    Q -->|Oui| S["Controller"]
    S --> T["Réponse HTTP"]
```

### Explication du flux

1. Le client envoie une requête HTTP vers le serveur.
2. `DelegatingFilterProxy` transmet la requête à `FilterChainProxy`.
3. `FilterChainProxy` sélectionne la `SecurityFilterChain` correspondante.
4. Les filtres de sécurité commencent à traiter la requête.
5. Le filtre d'authentification récupère les identifiants selon le mécanisme utilisé.
6. `AuthenticationManager` reçoit la demande d'authentification.
7. `ProviderManager` sélectionne un `AuthenticationProvider`.
8. Le provider vérifie les informations d'identification.
9. Si l'authentification réussit, le contexte de sécurité est mis à jour.
10. Le mécanisme d'autorisation vérifie les permissions nécessaires.
11. Si l'utilisateur possède les droits nécessaires, la requête atteint le contrôleur.
12. Le contrôleur exécute le traitement demandé et retourne une réponse HTTP.

**Remarque :** Ce schéma représente un flux simplifié. L'ordre réel des filtres et les composants d'authentification dépendent de la configuration et du mécanisme utilisé. `ExceptionTranslationFilter` intervient notamment autour du contrôle d'autorisation pour gérer les exceptions de sécurité.

---

## 2.6. Résumé des composants

| Composant | Responsabilité principale |
|---|---|
| DelegatingFilterProxy | Relier le conteneur Servlet à Spring Security. |
| FilterChainProxy | Sélectionner la chaîne de filtres appropriée. |
| SecurityFilterChain | Définir les filtres applicables aux requêtes. |
| BasicAuthenticationFilter | Traiter HTTP Basic. |
| UsernamePasswordAuthenticationFilter | Traiter l'authentification par formulaire. |
| ExceptionTranslationFilter | Gérer les exceptions de sécurité. |
| AuthorizationFilter | Vérifier les autorisations. |
| Authentication | Représenter les informations d'authentification. |
| AuthenticationManager | Coordonner l'authentification. |
| ProviderManager | Sélectionner un fournisseur d'authentification. |
| AuthenticationProvider | Vérifier les informations d'authentification. |
| SecurityContextHolder | Accéder au contexte de sécurité courant. |

---

## Conclusion générale

Spring Security repose sur une architecture composée de filtres et de composants spécialisés.

- **Architecture des filtres :** Intercepte et traite les requêtes HTTP.
- **Architecture de l'authentification :** Vérifie l'identité des utilisateurs.
- **Gestion des authorities :** Représente les droits accordés aux utilisateurs.
- **SecurityContextHolder :** Permet de consulter le contexte de sécurité courant.
- **AuthorizationFilter :** Contrôle les autorisations avant l'accès aux ressources.

