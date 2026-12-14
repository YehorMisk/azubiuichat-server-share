# azubiuichat-server-share

Chat-Backend (Spring Boot, H2-Datenbank) aus der Ausbildung, nach der API-Spezifikation in `azubiuichat-server/docs/api-spec-1.0.3.yml`.

## Inhalt

| Pfad | Beschreibung |
|---|---|
| [`azubiuichat-server/`](azubiuichat-server) | Das Projekt, entpackt (zum Durchlesen im Browser) |
| [`azubiuichat-server.zip`](azubiuichat-server.zip) | Dasselbe als ZIP zum Herunterladen |

## Schnellstart

Voraussetzungen: Java 17 oder neuer.

```bash
unzip azubiuichat-server.zip -d azubiuichat-server
cd azubiuichat-server
./mvnw spring-boot:run
```

Der Server läuft danach auf `http://localhost:8080`. Beispiele für `curl` und alle Endpunkte stehen in der [Projekt-README](azubiuichat-server/README.md).

Hinweis: Die ZIP enthält nur die Quelldateien (kein `.git`, kein `target/`, keine Datenbankdatei).
