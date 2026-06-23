# ChaCuN

Digital implementation of **ChaCuN**, a tile-based strategy board game developed as part of the Object-Oriented Programming course (CS-108) at EPFL.

## Gameplay

Players take turns placing tiles on a board to form and close areas (forests, meadows, rivers). Occupants (pawns and huts) can be placed on zones to score points when areas are closed. Special tiles featuring menhirs grant bonus turns.

- 2 to 5 players
- Tile placement with rotation
- Zone-based scoring (forests, rivers, meadows, hunting traps, pit traps)
- Shaman and logboat special powers
- Action encoding/decoding for replay

## Tech stack

- **Java 21** with preview features
- **JavaFX 22** for the GUI
- **JUnit 5** for testing

## Setup

### Requirements

- JDK 21 (Temurin recommended)
- JavaFX 22 SDK — download from [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx/)
- IntelliJ IDEA

### IntelliJ configuration

1. Open the project in IntelliJ
2. Go to **File > Project Structure > Libraries**
3. Add the JavaFX 22 `lib/` folder as a library named **`OpenJFX 22`**
4. JUnit 5 is configured via Maven — IntelliJ will download it automatically

### Running

Pass player names as program arguments (2–5 names):

```
Alice Bob Charlie
```

Optional seed for reproducible tile shuffling:

```
--seed=12345 Alice Bob
```

## Project structure

```
src/
├── ch/epfl/chacun/       # Core game logic
│   ├── Board.java
│   ├── GameState.java
│   ├── MessageBoard.java
│   ├── ActionEncoder.java
│   └── ...
│   └── gui/              # JavaFX interface
│       ├── Main.java
│       ├── BoardUI.java
│       ├── PlayersUI.java
│       └── ...
test/                     # JUnit 5 tests
resources/                # CSS stylesheets
```

## Authors

- Jeanne
- Guillaume
