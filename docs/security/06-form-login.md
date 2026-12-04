# 06. Form Login

## 1. Principe de Form Login

Form Login est un mécanisme d'authentification de Spring Security qui permet à un utilisateur de se connecter avec un username et un password à travers un formulaire HTML.

Spring Security peut générer automatiquement une page de connexion si aucune page personnalisée n'est configurée.

## 2. Les principaux filtres

- **DefaultLoginPageGeneratingFilter :** Génère automatiquement une page de connexion lorsque Form Login est activé et qu'aucune page personnalisée n'est définie.
- **UsernamePasswordAuthenticationFilter :** Intercepte la requête POST `/login`, récupère le username et le password et lance le processus d'authentification.

## 3. Processus d'authentification

Lorsqu'un utilisateur soumet le formulaire de connexion :

1. Le navigateur envoie une requête POST `/login`.
2. `UsernamePasswordAuthenticationFilter` récupère les identifiants.
3. Il crée un objet `UsernamePasswordAuthenticationToken`.
4. `AuthenticationManager` reçoit la demande d'authentification.
5. `DaoAuthenticationProvider` récupère l'utilisateur depuis la base de données à l'aide de `UserDetailsService`.
6. Il vérifie le mot de passe avec `PasswordEncoder`.
7. Si les identifiants sont corrects, l'authentification réussit.

## 4. SecurityContext et HttpSession

- **SecurityContext :** Contient les informations de l'utilisateur authentifié.
- **SecurityContextHolder :** Permet d'accéder au SecurityContext pendant le traitement de la requête.
- **HttpSessionSecurityContextRepository :** Permet de sauvegarder et récupérer le SecurityContext depuis la session HTTP.

Après une authentification réussie, le contexte de sécurité est généralement enregistré dans la session pour conserver l'état de connexion entre les requêtes.

## 5. Cookie JSESSIONID

`JSESSIONID` est un cookie généré par le serveur pour identifier la session HTTP d'un utilisateur.

Le navigateur renvoie ce cookie lors des requêtes suivantes afin que le serveur retrouve la session correspondante.

## 6. Gestion des erreurs de connexion

Si les identifiants sont incorrects, l'authentification échoue et Spring Security redirige généralement l'utilisateur vers la page de connexion avec un paramètre d'erreur.

Exemple : `/login?error`

## 7. Gestion des redirections

Spring Security propose plusieurs mécanismes :

- **defaultSuccessUrl() :** Définit l'URL vers laquelle rediriger l'utilisateur après une connexion réussie.
- **failureUrl() :** Définit l'URL en cas d'échec de connexion.
- **successHandler() :** Permet de personnaliser le traitement après une authentification réussie.
- **failureHandler() :** Permet de personnaliser le traitement après un échec d'authentification.

## 8. Personnalisation de la page de connexion

`loginPage()` permet de définir une page de connexion personnalisée au lieu d'utiliser la page générée automatiquement par Spring Security.

## 9. Relation entre Form Login et CSRF

CSRF protège les formulaires contre les requêtes malveillantes provenant d'autres sites.

Spring Security active généralement la protection CSRF par défaut. Un token CSRF doit être envoyé avec les formulaires POST, notamment le formulaire de connexion.

## 10. LogoutFilter

`LogoutFilter` intercepte les requêtes de déconnexion, généralement POST `/logout`.

Il permet de :

- Invalider la session HTTP.
- Effacer le SecurityContext.
- Supprimer les informations d'authentification.
- Rediriger l'utilisateur après la déconnexion.

## Conclusion

Form Login permet d'authentifier les utilisateurs avec un formulaire HTML et de conserver leur état de connexion grâce à une session HTTP.

Il utilise plusieurs composants de Spring Security pour gérer l'authentification, les sessions, les redirections, les erreurs et la déconnexion.

**Remarque :** Form Login est étudié uniquement sur le plan documentaire dans cette phase. Aucune implémentation n'est demandée.