# 07. UserDetails, Authentication Providers et Password Encoders

## 1. UserDetails

**Définition :** `UserDetails` est une interface Spring Security qui représente les informations d'un utilisateur utilisé pour l'authentification.

Elle contient principalement :
- Username.
- Password.
- Authorities (rôles et permissions).
- État du compte (actif, expiré, verrouillé).

**Exemple EventPro :** Un utilisateur possède un email, un mot de passe et un rôle comme ADMIN ou CLIENT.

## 2. UserDetailsService

**Définition :** `UserDetailsService` est une interface qui permet de récupérer un utilisateur à partir de son username.

Elle possède principalement la méthode :

```java
UserDetails loadUserByUsername(String username);
```

**Exemple EventPro :** Spring Security recherche un utilisateur dans la base de données à partir de son email.

## 3. AuthenticationManager

**Définition :** `AuthenticationManager` est responsable de gérer le processus d'authentification.

Il reçoit une demande d'authentification et la transmet à un fournisseur capable de la traiter.

## 4. AuthenticationProvider

**Définition :** `AuthenticationProvider` est une interface qui définit comment authentifier un utilisateur.

Il vérifie les informations d'identification et retourne un objet Authentication si l'authentification réussit.

## 5. DaoAuthenticationProvider

**Définition :** `DaoAuthenticationProvider` est un fournisseur d'authentification qui utilise `UserDetailsService` pour récupérer l'utilisateur et `PasswordEncoder` pour vérifier son mot de passe.

**Fonctionnement :**
1. Récupère l'utilisateur avec UserDetailsService.
2. Récupère son mot de passe enregistré.
3. Vérifie le mot de passe avec PasswordEncoder.
4. Retourne une authentification réussie ou une erreur.

## 6. PasswordEncoder

**Définition :** `PasswordEncoder` est une interface Spring Security utilisée pour encoder et vérifier les mots de passe.

Les mots de passe ne doivent jamais être stockés en clair dans la base de données.

### Principales méthodes

- `encode()` : transforme un mot de passe en empreinte sécurisée.
- `matches()` : vérifie si un mot de passe correspond à une empreinte enregistrée.

### BCryptPasswordEncoder

**Définition :** Algorithme de hachage sécurisé utilisé pour protéger les mots de passe.

Il utilise un salt et un facteur de coût pour rendre les attaques par force brute plus difficiles.

**Exemple :**

```java
@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

## 7. Différence entre les composants

| Composant | Rôle |
|---|---|
| UserDetails | Représente les informations de l'utilisateur. |
| UserDetailsService | Recherche l'utilisateur. |
| AuthenticationManager | Coordonne l'authentification. |
| AuthenticationProvider | Effectue l'authentification. |
| DaoAuthenticationProvider | Authentifie avec les données d'une source utilisateur. |
| PasswordEncoder | Protège et vérifie les mots de passe. |

## 8. Exemple du processus d'authentification

Dans EventPro, lorsqu'un CLIENT se connecte :

1. Il saisit son email et son mot de passe.
2. AuthenticationManager reçoit la demande.
3. DaoAuthenticationProvider utilise UserDetailsService pour rechercher le CLIENT.
4. PasswordEncoder vérifie le mot de passe.
5. Si les informations sont correctes, Spring Security valide l'authentification et récupère les authorities de l'utilisateur.

## Conclusion

Ces composants permettent à Spring Security de rechercher les utilisateurs, vérifier leurs identifiants, protéger leurs mots de passe et gérer leur authentification.