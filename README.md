# azubiuichat-server-share

Chat-Backend (Spring Boot, H2-Datenbank) aus der Ausbildung, nach der API-Spezifikation in `azubiuichat-server/docs/api-spec-1.0.3.yml`.

## Inhalt

| Pfad | Beschreibung |
|---|---|
| [`azubiuichat-server/`](azubiuichat-server) | Das Projekt, entpackt (zum Durchlesen im Browser) |
| [`azubiuichat-server.zip`](azubiuichat-server.zip) | Dasselbe als ZIP zum Herunterladen |

Die ZIP enthält nur die Quelldateien (kein `.git`, kein `target/`, keine Datenbankdatei).

## So startest du den Server

### 1. Voraussetzungen

- **Java 21 oder neuer.** Prüfen mit:
  ```bash
  java -version
  ```
  Maven musst du nicht installieren, der mitgelieferte Maven Wrapper (`mvnw`) lädt es selbst.
- Internetverbindung beim ersten Start (Maven lädt die Abhängigkeiten herunter).

### 2. Projekt holen

Entweder die ZIP herunterladen und entpacken:

```bash
unzip azubiuichat-server.zip -d azubiuichat-server
cd azubiuichat-server
```

oder den Ordner [`azubiuichat-server/`](azubiuichat-server) direkt aus diesem Repository verwenden:

```bash
git clone https://github.com/YehorMisk/azubiuichat-server-share.git
cd azubiuichat-server-share/azubiuichat-server
```

### 3. Starten

Linux / macOS:

```bash
./mvnw spring-boot:run
```

Windows (Eingabeaufforderung):

```bat
mvnw.cmd spring-boot:run
```

Wenn im Terminal etwas wie `Started ... in ... seconds` steht, läuft der Server auf **http://localhost:8080**. Beim ersten Start wird automatisch die Datenbank unter `data/` angelegt.

Falls `./mvnw` nicht ausführbar ist: `chmod +x mvnw`.

### 4. Ausprobieren

In einem zweiten Terminal:

```bash
BASE=http://localhost:8080
J="Content-Type: application/json"

curl -X POST $BASE/register -H "$J" -d '{"username":"alice","password":"pw123"}'
curl -X POST $BASE/login    -H "$J" -d '{"username":"alice","password":"pw123"}'
```

Der erste registrierte Nutzer wird Moderator, alle weiteren bekommen `write`. Weitere Beispiele (Nachrichten, Stream, Berechtigungen) und alle Endpunkte stehen in der [Projekt-README](azubiuichat-server/README.md).

### 5. Stoppen

Im Terminal, in dem der Server läuft: `Strg + C`.

## Häufige Probleme

| Problem | Lösung |
|---|---|
| `release version 21 not supported` oder ähnlich | Die Java-Version ist zu alt, Java 21 installieren |
| `Port 8080 was already in use` | Anderes Programm beendet den Port, oder mit `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` starten |
| `Permission denied: ./mvnw` | `chmod +x mvnw` |
