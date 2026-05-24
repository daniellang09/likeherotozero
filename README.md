# Like Hero To Zero

Eine Jakarta EE Webanwendung zur Visualisierung globaler CO2-Emissionen.

## Technologie-Stack

| Komponente | Technologie |
|------------|-------------|
| Platform | Jakarta EE 10 |
| Application Server | WildFly mit Jakarta-EE-10-Unterstuetzung |
| Web Framework | JSF 4.0 (Jakarta Faces) |
| Dependency Injection | CDI 3.1 |
| Business Components | EJB (Stateless, Singleton) |
| ORM | JPA 3.1 mit Hibernate 6.4.4.Final |
| Datenbank | MySQL 8.0 |
| Authentifizierung | Session-Login mit PBKDF2-Hashing |
| Build Tool | Maven |
| Visualisierung | Chart.js 4.x |

## Voraussetzungen

- Java 17 oder hoeher
- Maven 3.x
- WildFly Application Server mit Jakarta-EE-10-Unterstuetzung
- MySQL 8.0 Datenbank
- MySQL Connector/J 9.1.0 (siehe `pom.xml`)

## Installation

### 1. Datenbank einrichten

```sql
CREATE DATABASE likeherotozero;
CREATE USER 'lh2z'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON likeherotozero.* TO 'lh2z'@'localhost';
FLUSH PRIVILEGES;
```

### 2. WildFly konfigurieren

Datenquelle in WildFly konfigurieren (`standalone.xml`):

```xml
<datasource jndi-name="java:/MySqlDS" pool-name="MySqlDS">
    <connection-url>jdbc:mysql://localhost:3306/likeherotozero</connection-url>
    <driver>mysql</driver>
    <security>
        <user-name>lh2z</user-name>
        <password>password</password>
    </security>
</datasource>
```

Die Anwendung erwartet die JNDI-Datasource:

```text
java:/MySqlDS
```

### 3. MySQL Connector installieren

Der Maven-Build nutzt MySQL Connector/J `9.1.0`. Falls der Treiber im WildFly-Modulpfad separat bereitgestellt wird, sollte dieselbe Version verwendet werden:

```bash
cp mysql-connector-j-9.1.0.jar $WILDFLY_HOME/modules/system/layers/base/com/mysql/main/
```

### 4. WildFly starten

```bash
$WILDFLY_HOME/bin/standalone.sh
```

### 5. Anwendung bauen und deployen

In einem zweiten Terminal:

```bash
cd likeherotozero
mvn clean package
cp target/likeherotozero.war $WILDFLY_HOME/standalone/deployments/
```

Die Anwendung ist danach unter `http://localhost:8080/likeherotozero/` verfuegbar.

## Projektstruktur

```text
likeherotozero/
├── src/main/
│   ├── java/com/daniel_lang/
│   │   ├── beans/           # CDI Managed Beans und EJB Services
│   │   ├── config/          # Sicherheitsbezogene Anwendungskonfiguration
│   │   └── model/           # JPA Entities
│   ├── resources/
│   │   ├── META-INF/        # persistence.xml
│   │   ├── i18n/            # Messages (Deutsch)
│   │   └── initial_data.csv # Seed-Daten
│   └── webapp/
│       ├── resources/css/   # Stylesheets
│       ├── secured/         # Loginabhaengiger Bearbeitungsbereich
│       ├── WEB-INF/         # Konfigurationsdateien
│       ├── index.xhtml      # Oeffentliche Startseite
│       └── login.xhtml      # Login-Seite
└── pom.xml
```

## Features

### Oeffentlich (ohne Login)

- Visualisierung der CO2-Emissionen nach Land
- Laenderauswahl ueber Dropdown
- Zeitreihe 1990-2024 mit Chart.js
- Globale Emissionsdaten als Standardansicht

### Loginabhaengiger Bereich

- Neue Emissionsdaten hinzufuegen
- Eigene Daten direkt bearbeiten
- Fremde Daten ueber einen Aenderungsantrag bearbeiten
- Loeschantraege fuer fremde Daten stellen
- Freigabe-Queue fuer Aenderungs- und Loeschantraege

## Benutzerkonten und Seeding

Beim Start fuehrt `StartupBean` die Initialisierung durch:

- Testbenutzer werden angelegt, falls sie noch nicht existieren.
- `initial_data.csv` wird importiert, falls noch keine Emissionsdaten vorhanden sind.
- CO2-Werte aus der CSV liegen in Tonnen vor und werden beim Import in Megatonnen umgerechnet.
- Importierte Emissionsdaten werden zufaellig einem der Testbenutzer zugeordnet, damit der Freigabeworkflow direkt ausprobiert werden kann.

Automatisch angelegte Testbenutzer:

| Username | Passwort |
|----------|----------|
| `scientist1` | `test` |
| `scientist2` | `test` |
| `scientist3` | `test` |

Die Passwoerter werden nicht im Klartext gespeichert. `UserService` hasht sie vor der Persistierung mit `Pbkdf2PasswordHash`.

## Authentifizierung

Die Anmeldung ist als sessionbasierter Login umgesetzt:

- `LoginBean` prueft die Anmeldedaten ueber `UserService`.
- `UserService` verifiziert das eingegebene Passwort gegen den gespeicherten PBKDF2-Hash.
- Nach erfolgreichem Login haelt `LoginBean` den angemeldeten Benutzer in der JSF-Session.
- Beim Logout wird die Session invalidiert.

Der Bereich `/secured/` ist im Prototyp primaer ueber UI- und Workflow-Logik loginabhaengig. Fuer eine produktionsnahe Version sollte zusaetzlich ein serverseitiger Zugriffsschutz ergaenzt werden, z. B. per Servlet-Filter oder `security-constraint`.

## Architektur

### Schichtenmodell

```text
┌─────────────────────────────────────┐
│     Praesentation (JSF/XHTML)       │
│  PublicBean, EditorBean, LoginBean  │
├─────────────────────────────────────┤
│     Business-Logik (EJB/CDI)        │
│   EmissionService, UserService      │
├─────────────────────────────────────┤
│     Persistenz (JPA/Hibernate)      │
│  User, Country, Emission, Request   │
└─────────────────────────────────────┘
```

### Datenbank-Schema

```text
countries (code PK, name)
    │
    │ 1:N
    ▼
emissions (id PK, year, co2_amount, country_code FK, submitted_by FK)
    │
    │ 1:N
    ▼
emissions_change_requests (id PK, type, emission_id FK, requested_by FK, ...)
```

## Entwicklung

### Build-Befehle

```bash
# Clean Build
mvn clean package

# Maven-Testphase ausfuehren (derzeit keine automatisierten Tests vorhanden)
mvn test
```

### Manuelles Deployment

```bash
# 1. WildFly starten
$WILDFLY_HOME/bin/standalone.sh

# 2. WAR bauen
mvn clean package

# 3. WAR deployen
cp target/likeherotozero.war $WILDFLY_HOME/standalone/deployments/
```

### Logs einsehen

```bash
tail -f $WILDFLY_HOME/standalone/log/server.log
```

## Bekannte Einschraenkungen

- Keine automatisierten Unit- oder Integrationstests
- Kein vollstaendiger serverseitiger Zugriffsschutz fuer `/secured/*`
- `hibernate.hbm2ddl.auto=update` ist fuer Entwicklung bequem, aber nicht fuer Produktion gedacht
- Demo-Benutzer verwenden das einfache Passwort `test`
- Filterung ist prototypisch umgesetzt; serverseitige Paginierung ist nicht umgesetzt

## Lizenz

Dieses Projekt wurde im Rahmen der Fallstudie IPWA02-01 an der IU Internationalen Hochschule erstellt.

## Autor

Daniel Lang  
Mai 2026
