# 04 – HTTP Basic Authentication

## 4.1. Présentation de HTTP Basic Authentication

### Définition

HTTP Basic Authentication est un mécanisme d'authentification HTTP qui permet à un client de transmettre un nom d'utilisateur et un mot de passe au serveur pour accéder à une ressource protégée.

Il fait partie des mécanismes d'authentification définis par le protocole HTTP.

### RFC 7617

- **Définition :** RFC 7617 est une spécification officielle publiée par l'IETF en septembre 2015.
- **Objectif :** Définir le fonctionnement du mécanisme HTTP Basic Authentication.
- **Fonctionnement :** Elle spécifie comment les identifiants sont construits, encodés en Base64 et transmis dans les requêtes HTTP.

**Principe :** Le client transmet ses identifiants dans chaque requête HTTP nécessitant une authentification.

---

## 4.2. Fonctionnement du header Authorization

### Header Authorization

- **Définition :** En-tête HTTP utilisé par le client pour transmettre ses informations d'authentification au serveur.
- **Fonctionnement :** Il contient le schéma d'authentification suivi des identifiants encodés en Base64.
- **Responsabilité :** Fournir les informations nécessaires au serveur pour authentifier le client.

### Format username:password

HTTP Basic utilise le format suivant :

```text
username:password
```

Les deux informations sont séparées par le caractère `:`.

Après encodage en Base64, le résultat est placé dans l'en-tête HTTP `Authorization` précédé du mot `Basic`.

**Format général :**

```http
Authorization: Basic <credentials>
```

### Exemple de requête HTTP

```http
GET /api/resource HTTP/1.1
Host: example.com
Authorization: Basic dXNlcjpwYXNzd29yZA==
```

Dans cet exemple :
- `Authorization` : en-tête qui transporte les identifiants.
- `Basic` : indique le mécanisme d'authentification utilisé.
- `dXNlcjpwYXNzd29yZA==` : représente les identifiants encodés en Base64.

---

## 4.3. Encodage et décodage Base64

### Définition de Base64

Base64 est un mécanisme d'encodage qui transforme des données binaires en une représentation textuelle composée de caractères ASCII.

Il utilise un alphabet de 64 caractères :
- Les lettres majuscules A-Z.
- Les lettres minuscules a-z.
- Les chiffres 0-9.
- Les caractères `+` et `/`.

Le caractère `=` peut être utilisé comme remplissage à la fin du résultat.

### 1. Encodage Base64

L'encodage consiste à transformer une chaîne de caractères en une représentation Base64.

**Exemple :**

Données originales :

```text
user:password
```

Résultat après encodage :

```text
dXNlcjpwYXNzd29yZA==
```

### 2. Décodage Base64

Le décodage consiste à transformer une représentation Base64 en données originales.

**Exemple :**

Données encodées :

```text
dXNlcjpwYXNzd29yZA==
```

Résultat après décodage :

```text
user:password
```

### 3. Pourquoi Base64 n'est pas un chiffrement ?

Base64 est un encodage et non un mécanisme de chiffrement.

| Encodage Base64 | Chiffrement |
|---|---|
| Transforme les données en représentation textuelle. | Transforme les données pour les rendre illisibles sans la clé appropriée. |
| Ne nécessite aucune clé. | Utilise une clé cryptographique. |
| Réversible facilement. | Nécessite une clé pour déchiffrer les données. |
| Ne garantit aucune confidentialité. | Permet de protéger la confidentialité. |

**Conclusion :** Toute personne qui intercepte les identifiants encodés en Base64 peut facilement les décoder et récupérer le nom d'utilisateur et le mot de passe.

---

## 4.4. Rôle de BasicAuthenticationFilter

### Définition

`BasicAuthenticationFilter` est un filtre de Spring Security responsable du traitement des requêtes utilisant HTTP Basic Authentication.

### Fonctionnement

1. Il intercepte les requêtes HTTP entrantes.
2. Il vérifie la présence de l'en-tête `Authorization`.
3. Il identifie le schéma `Basic`.
4. Il récupère les identifiants encodés en Base64.
5. Il décode les identifiants pour récupérer le username et le password.
6. Il crée un objet d'authentification.
7. Il transmet cet objet à l'AuthenticationManager.
8. Si l'authentification réussit, le contexte de sécurité est mis à jour.

### Responsabilité

Permettre le traitement des identifiants HTTP Basic et leur transmission au mécanisme d'authentification de Spring Security.

**Remarque :** `BasicAuthenticationFilter` intervient uniquement lorsque HTTP Basic est activé dans la configuration de Spring Security.

---

## 4.5. Challenge WWW-Authenticate

### Définition

`WWW-Authenticate` est un en-tête HTTP envoyé par le serveur pour indiquer au client le mécanisme d'authentification nécessaire pour accéder à une ressource protégée.

### Fonctionnement

Lorsqu'un client tente d'accéder à une ressource protégée sans fournir d'identifiants valides, le serveur peut retourner une réponse HTTP 401 accompagnée de l'en-tête `WWW-Authenticate`.

**Exemple de réponse HTTP :**

```http
HTTP/1.1 401 Unauthorized
WWW-Authenticate: Basic realm="Restricted Area"
```

Dans cet exemple :
- `401 Unauthorized` : indique que l'authentification est nécessaire ou a échoué.
- `WWW-Authenticate` : indique le mécanisme d'authentification attendu.
- `Basic` : indique HTTP Basic Authentication.
- `realm` : identifie l'espace de protection auquel appartient la ressource.

### Différence entre Authorization et WWW-Authenticate

| Header | Utilisation |
|---|---|
| Authorization | Envoyé par le client pour transmettre ses identifiants. |
| WWW-Authenticate | Envoyé par le serveur pour annoncer le mécanisme d'authentification attendu. |

**Objectif :** Permettre au client de connaître le mécanisme d'authentification nécessaire pour accéder à une ressource protégée.

---

## 4.6. Importance de HTTPS

### Définition

HTTPS est la version sécurisée de HTTP. Il utilise TLS (Transport Layer Security) pour protéger les communications entre le client et le serveur.

### Pourquoi HTTPS est indispensable avec HTTP Basic ?

HTTP Basic transmet les identifiants sous forme Base64, qui ne fournit aucune protection cryptographique.

Sans HTTPS :
- Un attaquant peut intercepter les requêtes HTTP.
- Il peut récupérer les identifiants encodés.
- Il peut décoder facilement les informations Base64.
- Il peut réutiliser les identifiants pour usurper l'identité de l'utilisateur.

Avec HTTPS :
- Les données sont chiffrées pendant leur transmission.
- Les identifiants sont protégés contre leur interception sur le réseau.
- L'intégrité des communications est protégée.
- Le client peut vérifier l'identité du serveur grâce à son certificat TLS.

**Conclusion :** HTTPS est indispensable pour utiliser HTTP Basic Authentication de manière sécurisée sur un réseau non fiable.

---

## 4.7. Avantages et limites de HTTP Basic Authentication

### Avantages

- **Simplicité :** Facile à comprendre et à mettre en place.
- **Standardisation :** Défini par une spécification officielle (RFC 7617).
- **Compatibilité :** Pris en charge par la majorité des clients HTTP.
- **Légèreté :** Ne nécessite pas de mécanisme complexe de gestion des tokens.
- **Intégration :** Facilement configurable avec Spring Security.

### Limites

- **Absence de chiffrement :** Base64 ne protège pas les identifiants.
- **Transmission répétée :** Les identifiants sont envoyés dans chaque requête nécessitant une authentification.
- **Gestion des identifiants :** Le client doit conserver et transmettre les identifiants.
- **Déconnexion :** HTTP Basic ne définit pas de mécanisme standard de déconnexion côté serveur.
- **Vol d'identifiants :** En cas d'interception sans HTTPS, les identifiants peuvent être récupérés et réutilisés.
- **Gestion des permissions :** HTTP Basic ne définit pas lui-même les rôles et les autorisations.

---

## 4.8. Résumé du fonctionnement

```mermaid
flowchart TD
    A["Client HTTP"] --> B["Demande d'accès à une ressource"]
    B --> C["Serveur HTTP"]
    C --> D["Réponse 401 Unauthorized"]
    D --> E["WWW-Authenticate: Basic"]
    E --> F["Client fournit username:password"]
    F --> G["Encodage Base64"]
    G --> H["Header Authorization: Basic"]
    H --> I["BasicAuthenticationFilter"]
    I --> J["Décodage Base64"]
    J --> K["AuthenticationManager"]
    K --> L{"Identifiants valides ?"}
    L -->|Oui| M["Accès autorisé"]
    L -->|Non| N["HTTP 401"]
```

**Remarque :** Le challenge `WWW-Authenticate` est généralement envoyé lorsqu'une authentification est nécessaire. Le client peut ensuite renvoyer une requête contenant le header `Authorization`.

---

## Conclusion générale

HTTP Basic Authentication est un mécanisme simple qui permet d'authentifier un utilisateur à partir de son nom d'utilisateur et de son mot de passe.

Les principaux concepts à retenir :

- **RFC 7617 :** Définit le fonctionnement de HTTP Basic Authentication.
- **Authorization :** Transporte les identifiants encodés en Base64.
- **Base64 :** Mécanisme d'encodage et non de chiffrement.
- **BasicAuthenticationFilter :** Traite les requêtes utilisant HTTP Basic dans Spring Security.
- **WWW-Authenticate :** Indique au client le mécanisme d'authentification attendu.
- **HTTPS :** Protège les identifiants pendant leur transmission grâce au chiffrement TLS.

HTTP Basic Authentication reste un mécanisme simple et pratique, mais son utilisation doit impérativement être accompagnée de HTTPS pour protéger les informations d'identification.