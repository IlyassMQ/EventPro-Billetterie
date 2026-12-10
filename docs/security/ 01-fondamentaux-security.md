# Documentation – Sécurité Web et API REST

## 1.1. Authentification et autorisation

### Authentification
L'authentification consiste à vérifier l'identité d'un utilisateur à l'aide de ses identifiants (email, mot de passe).

**Exemple EventPro :** Un utilisateur se connecte avec son email et son mot de passe.

### Autorisation
L'autorisation consiste à vérifier si un utilisateur possède les droits nécessaires pour accéder à une ressource ou effectuer une action.

**Exemple EventPro :** Seul un ADMIN peut gérer les utilisateurs.

### Différence entre HTTP 401 et HTTP 403

- **HTTP 401 Unauthorized :** L'utilisateur n'est pas authentifié ou ses identifiants sont invalides.
- **HTTP 403 Forbidden :** L'utilisateur est authentifié, mais ne possède pas les permissions nécessaires.

### Rôles, permissions et authorities

- **Rôle :** Définit la catégorie d'un utilisateur (ADMIN, ORGANIZER, CLIENT, AGENT).
- **Permission :** Définit une action précise qu'un utilisateur peut effectuer (créer un événement, supprimer un billet).
- **Authority :** Représente un droit accordé à un utilisateur dans Spring Security. Elle peut représenter un rôle ou une permission.

### Principe du moindre privilège

Chaque utilisateur doit posséder uniquement les droits nécessaires pour effectuer son travail.

**Exemple EventPro :** Un CLIENT peut acheter des billets, mais ne peut pas supprimer un événement.

---

## 1.2. Principales attaques Web

### 1. Brute Force

- **Définition :** Attaque qui consiste à essayer plusieurs mots de passe jusqu'à trouver le bon.
- **Fonctionnement :** L'attaquant automatise plusieurs tentatives de connexion.
- **Exemple EventPro :** Un attaquant essaie plusieurs mots de passe sur le compte d'un ADMIN.
- **Risques :** Accès non autorisé et vol de comptes.
- **Protection :** Limitation des tentatives, CAPTCHA, mots de passe forts et authentification multifacteur (MFA).

### 2. Cross-Site Scripting (XSS)

- **Définition :** Injection de code JavaScript malveillant dans une page web.
- **Fonctionnement :** L'attaquant injecte un script qui sera exécuté dans le navigateur d'une victime.
- **Exemple EventPro :** Un utilisateur injecte un script malveillant dans la description d'un événement.
- **Risques :** Vol de session, modification de contenu et vol de données.
- **Protection :** Validation des entrées, encodage des sorties et Content Security Policy (CSP).

### 3. Cross-Site Request Forgery (CSRF)

- **Définition :** Attaque qui pousse un utilisateur authentifié à effectuer une action sans son consentement.
- **Fonctionnement :** L'attaquant utilise le navigateur de la victime pour envoyer une requête malveillante.
- **Exemple EventPro :** Un utilisateur connecté visite un site malveillant qui tente d'annuler une réservation.
- **Risques :** Modification des données et actions non autorisées.
- **Protection :** CSRF Token, cookies SameSite et vérification de l'origine des requêtes.

### 4. Session Fixation

- **Définition :** Attaque qui consiste à imposer à une victime un identifiant de session connu par l'attaquant.
- **Fonctionnement :** L'attaquant récupère ou impose un identifiant de session avant la connexion de la victime.
- **Exemple EventPro :** Un attaquant impose un identifiant de session à un ORGANIZER, puis tente de réutiliser cette session après sa connexion.
- **Risques :** Usurpation d'identité et accès au compte.
- **Protection :** Régénérer l'identifiant de session après authentification et utiliser des cookies sécurisés.

### 5. Session Hijacking

- **Définition :** Attaque qui consiste à voler l'identifiant de session d'un utilisateur.
- **Fonctionnement :** L'attaquant récupère le cookie de session pour se connecter à la place de la victime.
- **Exemple EventPro :** Un attaquant vole le cookie d'un ADMIN et accède à son espace.
- **Risques :** Usurpation d'identité et accès aux données sensibles.
- **Protection :** HTTPS, cookies HttpOnly et Secure, expiration des sessions et renouvellement des identifiants.

### 6. Broken Object Level Authorization (BOLA)

- **Définition :** Vulnérabilité qui permet d'accéder aux données d'un autre utilisateur en modifiant l'identifiant d'une ressource.
- **Fonctionnement :** L'attaquant modifie l'ID dans une requête API pour accéder à un objet qui ne lui appartient pas.
- **Exemple EventPro :** Un CLIENT modifie `/api/reservations/10` en `/api/reservations/11` pour consulter la réservation d'un autre CLIENT.
- **Risques :** Fuite de données et modification ou suppression non autorisée.
- **Protection :** Vérifier côté backend que l'utilisateur possède le droit d'accéder à chaque ressource.

---

## 1.3. Sécurité des communications

### HTTPS

HTTPS est la version sécurisée de HTTP. Il utilise TLS pour protéger les communications entre le client et le serveur.

### TLS (Transport Layer Security)

TLS est un protocole qui sécurise les échanges réseau grâce au chiffrement et à des mécanismes d'intégrité et d'authentification.

### Les trois principes de sécurité

- **Confidentialité :** Empêche les personnes non autorisées de lire les données.
- **Intégrité :** Garantit que les données ne sont pas modifiées pendant leur transmission.
- **Authenticité :** Permet de vérifier l'identité du serveur grâce à son certificat numérique.

### HSTS (HTTP Strict Transport Security)

HSTS est un mécanisme qui oblige le navigateur à communiquer avec un site uniquement en HTTPS pendant une période définie.

### Pourquoi HTTPS est indispensable pour HTTP Basic ?

HTTP Basic transmet les identifiants sous forme Base64, qui n'est pas un chiffrement.

Sans HTTPS, un attaquant peut intercepter et récupérer les identifiants.

**Conclusion :** HTTPS est indispensable pour protéger les identifiants pendant leur transmission.

---

## 1.4. Sécurité des API REST

### Pourquoi le frontend ne peut pas assurer seul la sécurité ?

Le frontend est exécuté dans le navigateur de l'utilisateur. Son code peut être inspecté, modifié ou contourné.

La sécurité doit donc être appliquée principalement dans le backend, qui contrôle les accès et valide les requêtes.

### Risques des appels directs avec Postman et cURL

Postman et cURL permettent d'envoyer directement des requêtes HTTP vers une API sans passer par l'interface frontend.

Un attaquant peut ainsi :

- Modifier les données envoyées.
- Contourner les validations du frontend.
- Accéder à des endpoints non autorisés.
- Modifier les identifiants dans les URL.
- Essayer d'accéder aux données d'autres utilisateurs.

**Exemple:** Un CLIENT utilise Postman pour appeler directement un endpoint réservé à ADMIN.

**Protection :** Vérifier l'authentification, les rôles, les permissions et les données côté backend.

### OWASP API Security Top 10 (2023)

L'OWASP API Security Top 10 présente les principales vulnérabilités de sécurité des API.

| Vulnérabilité | Définition courte |
|---|---|
| API1 - BOLA | Accès à un objet sans vérifier les droits de son propriétaire. |
| API2 - Broken Authentication | Mauvaise gestion de l'authentification permettant l'usurpation d'identité. |
| API3 - Broken Object Property Level Authorization | Accès ou modification de propriétés d'un objet sans autorisation. |
| API4 - Unrestricted Resource Consumption | Consommation excessive des ressources du serveur. |
| API5 - Broken Function Level Authorization | Accès à des fonctionnalités sans les permissions nécessaires. |
| API6 - Unrestricted Access to Sensitive Business Flows | Exploitation abusive de fonctionnalités métier sensibles. |
| API7 - Server Side Request Forgery (SSRF) | Le serveur est manipulé pour effectuer des requêtes vers des ressources non autorisées. |
| API8 - Security Misconfiguration | Mauvaise configuration des mécanismes de sécurité. |
| API9 - Improper Inventory Management | Mauvaise gestion des endpoints et versions des API. |
| API10 - Unsafe Consumption of APIs | Utilisation non sécurisée des données provenant d'API externes. |

### Defense in Depth (Défense en profondeur)

La défense en profondeur consiste à mettre en place plusieurs couches de sécurité pour protéger une application.

**Exemple EventPro :**

- **Première couche :** HTTPS pour sécuriser les communications.
- **Deuxième couche :** Spring Security pour l'authentification.
- **Troisième couche :** Gestion des rôles et permissions.
- **Quatrième couche :** Validation des données avec Bean Validation.
- **Cinquième couche :** Vérification des droits d'accès aux ressources.
- **Sixième couche :** Journalisation et surveillance des activités.

**Objectif :** Si une couche de sécurité est contournée, les autres continuent de protéger l'application.

---
