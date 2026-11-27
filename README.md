# Multiplayer Texas Hold'em Poker

A networked Texas Hold'em game written in Java. Two to nine players connect to a central server over TCP and play through a Swing desktop GUI. You can save a game and finish it later.

Built for **COP3252 at Florida State University**.

## Features

- **Client–server multiplayer over TCP sockets.** One player hosts and the others join by IP, either on the same machine or on the same local network.
- **Thread-per-connection server.** Each player gets a `ClientHandler` thread, so many sessions run at once while the server stays the single source of truth for game state.
- **Custom message protocol.** Serialized `GameMessage` objects carry enum-typed actions (`fold`, `check`, `call`, `raise`) and server updates (`updateState`, `yourTurn`, `gameOver`).
- **Hand evaluation.** Ranks all 10 hand categories, from high card to royal flush.
- **Phase-based game state machine.** Each hand moves through pre-flop → flop → turn → river → showdown, with small and big blinds.
- **Event-driven Swing GUI.** A table view, a control panel with fold, check, call, and raise buttons, and live chip and bet tracking.
- **Save and load.** Use the **Game** menu to write the full game state to disk and load it later.

## Architecture

```
          ┌───────────────────────────────┐
          │          PokerServer          │  holds the PokerGame state
          │  (ServerSocket, port 12345)   │
          └──────┬─────────┬─────────┬────┘
        ClientHandler ClientHandler ...    one thread per player
                 │ GameMessage over TCP (Java serialization)
          ┌──────▼──────┐ ┌─────────────┐
          │ PokerClient │ │ PokerClient │ ...
          │ PokerFrame  │ │ PokerFrame  │   Swing UI: GamePanel + ControlPanel
          └─────────────┘ └─────────────┘
```

| Class | Role |
|-------|------|
| `Main` | Entry point: choose **Start Server** or **Join Game** |
| `PokerServer` / `ClientHandler` | Accepts connections and relays player actions to the game |
| `PokerGame` | Game rules, betting rounds, blinds, phases, and winner selection |
| `HandEvaluator` / `HandRank` | Ranks a player's best hand |
| `Card` / `Deck` / `Suit` / `Hand` / `Player` | Core domain model |
| `GameMessage` | Serializable message type for the client–server protocol |
| `PokerClient` | Network client that sends actions and applies state updates |
| `PokerFrame` / `GamePanel` / `ControlPanel` | Swing GUI, plus the save/load menu |

## Running it

Requires **JDK 17 or newer**.

```bash
# Compile
javac -d out src/*.java

# Run
java -cp out Main
```

To build a runnable JAR:

```bash
jar cfe poker.jar Main -C out .
java -jar poker.jar
```

### Playing a game

1. One player picks **Start Server** and enters the number of players (2–9).
2. Every player, including the host, runs the program again and picks **Join Game**. On the host's machine, enter `localhost`. Everyone else enters the host's local IP address.
3. The hand starts once all players have connected.

The server listens on port **12345**. Players on other machines need to be on the same network, and that port must not be blocked by a firewall.
