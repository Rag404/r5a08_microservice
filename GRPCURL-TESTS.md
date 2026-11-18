# Scenarios de test grpcurl

Ces tests interrogent directement le serveur gRPC de MS-User, sans passer
par l'API Gateway. Le port `9090` doit etre expose par Docker Compose.

Depuis la racine du projet, demarrer les services :

```cmd
docker compose up -d --build user-db ms-user
```

Le fichier de contrat utilise par `grpcurl` est :

```text
ms-user\src\main\proto\user.proto
```

## 1. Verifier les services exposes

Dans Windows CMD :

```cmd
grpcurl.exe -plaintext -import-path "ms-user\src\main\proto" -proto user.proto localhost:9090 list
```

Resultat attendu : la liste contient notamment :

```text
UserService
```

## 2. Afficher la description du service

```cmd
grpcurl.exe -plaintext -import-path "ms-user\src\main\proto" -proto user.proto localhost:9090 describe UserService
```

Resultat attendu : la description contient la methode
`GetUser(UserRequest) returns (UserReply)`.

## 3. Interroger un utilisateur existant

```cmd
grpcurl.exe -plaintext -import-path "ms-user\src\main\proto" -proto user.proto -d "{\"id\":1}" localhost:9090 UserService/GetUser
```

Remplacer `1` par un identifiant existant.

Resultat attendu :

```json
{
  "id": "1",
  "nom": "Martin",
  "prenom": "Alice",
  "exists": true
}
```

Les champs `nom` et `prenom` peuvent etre absents si leur valeur est
`NULL` en base, car ils sont declares `optional` dans le contrat protobuf.

## 4. Interroger un utilisateur inexistant

```cmd
grpcurl.exe -plaintext -import-path "ms-user\src\main\proto" -proto user.proto -d "{\"id\":999999}" localhost:9090 UserService/GetUser
```

Resultat attendu :

```json
{
  "exists": false
}
```

Le serveur doit repondre normalement avec `exists: false`, sans erreur
gRPC ni exception serveur.

## 5. Tester un identifiant invalide

Le champ `id` est de type `int64`. Une valeur non numerique doit etre
refusee par `grpcurl` :

```cmd
grpcurl.exe -plaintext -import-path "ms-user\src\main\proto" -proto user.proto -d "{\"id\":\"abc\"}" localhost:9090 UserService/GetUser
```

Resultat attendu : `grpcurl` affiche une erreur de validation du message,
car `abc` n'est pas un entier `int64`.
