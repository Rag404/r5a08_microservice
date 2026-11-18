# Scenarios de test Postman

Ces tests utilisent l'API Gateway exposee sur `http://localhost:8079`.
Demarrer la stack avant les tests :

```cmd
docker compose up -d --build
```

## 1. Creer un utilisateur

- Methode : `POST`
- URL : `http://localhost:8079/users`
- Header : `Content-Type: application/json`
- Body `raw` / `JSON` :

```json
{
  "firstName": "Alice",
  "lastName": "Martin",
  "email": "alice.martin@example.com",
  "password": "secret123"
}
```

Resultat attendu : HTTP `201 Created`. La reponse contient l'identifiant,
le prenom, le nom et l'email, mais jamais le mot de passe.

Noter l'identifiant retourne, par exemple `1`, pour les tests suivants.

## 2. Lire un utilisateur

- Methode : `GET`
- URL : `http://localhost:8079/users/1`

Remplacer `1` par l'identifiant obtenu au test precedent.

Resultat attendu : HTTP `200 OK` avec les informations de l'utilisateur,
sans son mot de passe.

## 3. Lister les utilisateurs

- Methode : `GET`
- URL : `http://localhost:8079/users`

Resultat attendu : HTTP `200 OK` avec un tableau d'utilisateurs.

## 4. Creer une localisation pour un utilisateur existant

- Methode : `POST`
- URL : `http://localhost:8079/locations`
- Header : `Content-Type: application/json`
- Body `raw` / `JSON` :

```json
{
  "userId": 1,
  "latitude": 47.658,
  "longitude": -2.760,
  "timestamp": "2026-10-03T18:30:00Z"
}
```

Remplacer `1` par un identifiant existant.

Resultat attendu : HTTP `201 Created`. MS-Location verifie l'utilisateur
avec MS-User via gRPC avant l'insertion.

## 5. Lire une localisation

- Methode : `GET`
- URL : `http://localhost:8079/locations/1`

Remplacer `1` par l'identifiant retourne au test precedent.

Resultat attendu : HTTP `200 OK` avec `id`, `userId`, `latitude`,
`longitude` et `timestamp`.

## 6. Lister les localisations d'un utilisateur

- Methode : `GET`
- URL : `http://localhost:8079/locations?userId=1`

Remplacer `1` par un identifiant existant.

Resultat attendu : HTTP `200 OK` avec les localisations associees
à cet utilisateur.

## 7. Refuser une localisation pour un utilisateur inexistant

- Methode : `POST`
- URL : `http://localhost:8079/locations`
- Header : `Content-Type: application/json`
- Body `raw` / `JSON` :

```json
{
  "userId": 999999,
  "latitude": 0,
  "longitude": 0
}
```

Resultat attendu : HTTP `404 Not Found`. Aucune localisation ne doit etre
enregistree et l'API ne doit pas retourner HTTP `500`.
