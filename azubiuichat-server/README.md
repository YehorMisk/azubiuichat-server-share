# AzubiUIchat-Server

Chat-Backend mit Spring Boot nach der API-Spezifikation in `docs/api-spec-1.0.3.yml`.
Datenbank: H2 (Datei unter `data/`).

## Starten

```bash
./mvnw spring-boot:run
```

Läuft auf `http://localhost:8080`. Der erste registrierte Nutzer wird Moderator, alle anderen bekommen `write`.

## Beispiele

```bash
BASE=http://localhost:8080
J="Content-Type: application/json"
```

Registrieren und anmelden:
```bash
curl -X POST $BASE/register -H "$J" -d '{"username":"alice","password":"pw123"}'
curl -X POST $BASE/register -H "$J" -d '{"username":"bob","password":"pw123"}'

ALICE=$(curl -s -X POST $BASE/login -H "$J" -d '{"username":"alice","password":"pw123"}' | jq -r .token)
BOB=$(curl -s -X POST $BASE/login -H "$J" -d '{"username":"bob","password":"pw123"}' | jq -r .token)
```

Nachricht senden und abrufen:
```bash
curl -X POST $BASE/messages -H "$J" -H "Authorization: Bearer $BOB" -d '{"content":"Hallo!"}'
curl "$BASE/messages?pageId=0" -H "Authorization: Bearer $BOB"
```

Stream (in einem zweiten Terminal):
```bash
curl -N $BASE/messages/stream -H "Authorization: Bearer $ALICE"
```

Berechtigungen:
```bash
curl $BASE/get-permission -H "Authorization: Bearer $BOB"
curl -X POST $BASE/set-permission -H "$J" -H "Authorization: Bearer $ALICE" -d '{"username":"bob","newLevel":"read"}'
```

## Datenbank ansehen (H2-Konsole)

In `application.properties` `spring.h2.console.enabled=true` setzen, Server neu starten und `http://localhost:8080/h2-console` öffnen.
JDBC URL: `jdbc:h2:file:./data/chatdb`, User: `sa`, Passwort leer.

## Endpunkte

| Methode | Pfad | Recht |
|---|---|---|
| POST | `/register`, `/login` | – |
| GET | `/messages?pageId=` | read |
| POST | `/messages` | write |
| GET | `/messages/stream` | read |
| GET | `/get-permission` | eigene immer, fremde nur moderate |
| POST | `/set-permission` | moderate |