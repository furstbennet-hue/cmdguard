# CmdGuard – Paper 26.2

Normale Spieler (ohne OP) sehen nur Befehle, die sie nutzen duerfen, und koennen keine Befehle wie /plugins
nutzen, die Plugins verraten. OPs (z.B. Admins/Mods aus SMPCore) sind ausgenommen.

## Bauen
Mit JDK 25 und Gradle:  `gradle build`  ->  `build/libs/CmdGuard-1.0.0.jar` in den `plugins/`-Ordner legen.
Oder das Projekt zu GitHub pushen: Tab "Actions" -> Artifact herunterladen.

## Bedienung
* `/cmdguard reload` laedt die config.yml neu (OP / Konsole).
* Gesperrte Befehle in `banned-commands` eintragen (oder mode: WHITELIST + `allowed-commands`).

## Zusaetzlicher Tipp
In der `server.properties` `enable-query=false` lassen, sonst kann man die Plugin-Liste ueber das Query-Protokoll abfragen.
