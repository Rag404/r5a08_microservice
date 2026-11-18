# R5.A.08 - TD2
_LEROUX Adrian, FAVENNEC Titouan_ \
_Groupe 3A2_

## Points de vigilance et discussion
### Couplage temporel
L’appel gRPC synchrone rend MS-Location indisponible dès que MS-User tombe. Il est possible de rendre MS-Location plus résilient en mettant en place de la communication asynchrone.

### Évolution du contrat gRPC
Si on ajoute un champ à `UserReply`, les deux microservices ne seront plus synchronisés.

<div style="page-break-after: always;"></div>

## Capture d'écran Postman
![](img.png)

<div style="page-break-after: always;"></div>

## Capture grpcurl
### Chercher un utilisateur existant
```
grpcurl -plaintext -import-path "ms-user\src\main\proto" -proto user.proto -d "{\"id\":1}" localhost:9090 UserService/GetUser
```
Résultat :
```json
{
    "id": "1",
    "nom": "Test",
    "prenom": "Postman",
    "exists": true
}
```

### Chercher un utilisateur inexistant
```
grpcurl -plaintext -import-path "ms-user\src\main\proto" -proto user.proto -d "{\"id\":999999}" localhost:9090 UserService/GetUser
```
Résultat :
```json
{}
```

### Chercher avec un id invalide
```
grpcurl -plaintext -import-path "ms-user\src\main\proto" -proto user.proto -d "{\"id\":\"abc\"}" localhost:9090 UserService/GetUser
```
Résultat :
```
Error invoking method "UserService/GetUser": error getting request data: strconv.ParseInt: parsing "abc": invalid syntax
```