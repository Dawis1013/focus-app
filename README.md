# Focus App - JavaFX Application

Pomodoro timer aplikace vytvořená v JavaFX s FXML.

## Požadavky

- Java 17 nebo vyšší
- Maven 3.6+

## Spuštění aplikace

\`\`\`bash
mvn clean javafx:run
\`\`\`

## Struktura projektu

\`\`\`
src/
├── main/
│   ├── java/main/
│   │   ├── Start.java              # Hlavní třída aplikace
│   │   └── controller/
│   │       ├── LoginController.java
│   │       ├── MainLayoutController.java
│   │       ├── TimerController.java
│   │       ├── SettingsController.java
│   │       └── StatisticsController.java
│   └── resources/
│       ├── fxml/
│       │   ├── Login.fxml
│       │   ├── MainLayout.fxml
│       │   ├── Timer.fxml
│       │   ├── Settings.fxml
│       │   └── Statistics.fxml
│       └── css/
│           └── styles.css
\`\`\`

## Funkce

- **Přihlašovací obrazovka**: Email a heslo formulář s možností registrace
- **Časovač**: Pomodoro timer s různými režimy (Focus, Short Break, Long Break)
- **Úkoly**: Seznam úkolů s možností označení jako dokončené
- **Nastavení**: Tmavý režim, synchronizace dat, správa účtu
- **Statistiky**: Týdenní přehled času stráveného soustředěním

## Technologie

- JavaFX 21
- FXML pro UI design
- CSS pro styling
- Maven pro build management
