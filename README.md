# Trifecta

**Trifecta** is a JavaFX sports-betting simulator built for CS 3443 (Application Programming) at UTSA.
Users create an account, fund a virtual wallet, and bet on real NFL games from the 2018–2022 seasons.
Games can be replayed play by play with live, changing odds, or skipped straight to the final score.
Every bet is then settled automatically against the game's real result. 

> No real money is involved. Cards, deposits and payouts are simulated.

---

## Contributors
- Nathan Garcia
- Michael McDonnell
- Joshua Moreno
- Aiden Da Costa
- Mohamed Eljamal
---

## Features

- **Accounts:** sign up (must be 21 or older) and log in. Accounts and wallet balances are saved to `users.csv`.
- **Dashboard:** browse every game in the dataset and launch a live game.
- **Markets:** pick a game and bet on six markets:
    - **Moneyline:** which team wins. Odds come from the pre-game win probability, with a 5% house edge.
    - **Spread:** a team wins by more than the line, or loses by less than it, at 1.91 odds.
    - **Total:** combined points over or under the line, at 1.91 odds.
- **Live Game:** replays a real game play by play. It shows the score, the situation, a win-probability chart, and odds that change after every play. Users can place live moneyline bets at the current odds.
- **Results:** final scores of games played in the app, how every market settled (WON / LOST / PUSH), and the user's bet history with payouts and net profit.
- **Wallet:** add and remove cards, deposit and withdraw, choose whether bets are paid from the wallet or a card, and view the transaction history.
- **Profile:** account details, betting stats, and changing email or password.
- **Navigation:** a menu bar on every screen after login. Full screen (**F11**, or the bar's Full Screen button) stays on when you change screens.
- **DISCLAIMER:** by "live" we mean as in while the application is iterating by each play of a game. If current games are desired, one would want to look towards solutions akin to BetRadar, SportsDataIO, nVenue, and EveryMatrix.
> Dates, weeks and final scores of unplayed games are hidden, so users can't look up how a real game ended before betting on it. Also serves in showing what the application would look like IF the games were live and current

---

## Requirements

| Requirement    | Details                                                                                         |
|----------------|-------------------------------------------------------------------------------------------------|
| **Java**       | JDK 27 Temurin                                                                                  | **JavaFX** | Downloaded automatically by Maven (no separate install needed) |
| **Maven**      | Included through the Maven Wrapper (`mvnw` / `mvnw.cmd`); no install needed                     |
| **Internet**   | Needed **only for the first build**, so Maven can download JavaFX. The app itself runs offline. |
| **Data files** | `data/gamefile.csv` and `data/plays.csv` (included in this repository)                          |

---

## How to Run

> **Important:** always run the app from the **project root folder** (the folder that contains `pom.xml` and `data/`).
> The app reads its data from the relative path `data/`, so it won't find the games if it's started from a different folder.

### Option 1: IntelliJ IDEA (recommended)

1. **File → Open…** and select the project root folder. IntelliJ will detect it as a Maven project.
2. Wait for Maven to finish importing (the progress bar at the bottom).
3. Make sure a JDK is set: **File → Project Structure → Project → SDK** (JDK 17+).
4. Open `src/main/java/edu/utsa/cs3443/trifecta/TrifectaApplication.java` and click the green ▶ next to `main`.
    - *Alternative:* open the **Maven** panel on the right and run **Plugins → javafx → javafx:run**.

### Option 2: Command line

From the project root:

```bash
# macOS / Linux
./mvnw clean javafx:run

# Windows
mvnw.cmd clean javafx:run
```

---

## Quick Start (Demo Walkthrough)

1. **Sign up:** click *Create an account*, fill in the form (date of birth must be 21+ years ago), then log in.
2. **Add money:** open **Wallet**, add a test card (for example `4111 1111 1111 1111`, a future expiration like `12/30`, CVV `123`), then deposit an amount such as `100`.
3. **Place a bet:** open **Markets**, search a team (e.g. `PHI`), click a game, pick a market, enter a stake, and press **Place Bet**.
4. **Finish the game:** either
    - press **Watch Live (bet as it plays)** to replay the game and keep betting live, or
    - press **Skip to Final** to end it instantly.
5. **See the outcome:** open **Results** to see the final score, how each market settled, and your payout. The wallet balance in the menu bar updates automatically.

---

## Project Structure (MVC)

```
├── data/
│   ├── gamefile.csv            # one row per NFL game (scores, spread, total, win probability)
│   └── plays.csv               # play-by-play rows used by the live game screen
├── users.csv                   # created automatically on first sign-up
├── src/main/java/edu/utsa/cs3443/trifecta/
│   ├── TrifectaApplication.java    # app entry point
│   ├── *Controller.java            # CONTROLLERS (one per screen)
│   ├── NavController.java          # shared parent class for the main screens' controllers
│   ├── SceneSwitcher.java          # loads FXML screens and keeps full screen on when switching
│   ├── NavBar.java                 # the menu bar added to every screen after login
│   └── modules/                    # MODEL classes (data + logic, no JavaFX)
└── src/main/resources/edu/utsa/cs3443/trifecta/
    └── *.fxml                      # VIEWS (one per screen)
```

| Layer | Classes / files | Responsibility |
|---|---|---|
| **Model** (`modules`) | `User`, `Better`, `UserStore`, `Wallet`, `CreditCard`, `PaymentMethod` (interface), `PaymentRecord`, `Games`, `GameStatus`, `Play`, `LiveGame`, `Bet`, `BetStatus`, `BetManager`, `MarketOption` | Accounts, payments, game data, odds, placing and settling bets, file I/O |
| **View** (`resources`) | `login-screen.fxml`, `signup-screen.fxml`, `dashboard-screen.fxml`, `live-game-screen.fxml`, `markets-screen.fxml`, `results-screen.fxml`, `wallet-screen.fxml`, `profile-screen.fxml` | Screen layouts |
| **Controller** | `LoginController`, `SignUpController`, `DashboardController`, `LiveGameController`, `MarketsController`, `ResultsController`, `WalletController`, `ProfileController` (+ `NavController`, `SceneSwitcher`, `NavBar`) | Handle user actions, call the model, update the view |

### Data File I/O

| File | Read / Write | Used by |
|---|---|---|
| `data/gamefile.csv` | Read | `Games`: loads every game (teams, final score, spread, total, win probability) |
| `data/plays.csv` | Read | `Play` / `LiveGame`: play-by-play data for live games |
| `users.csv` | Read **and** write | `UserStore`: accounts and wallet balances (`userID,userName,email,password,DOB,balance`) |

---

## UML Diagram

The UML class diagram is in `docs/TrifectaCodeDesign(1).png`

---

## Known Issues

- **Only accounts and balances are saved.** Bets, saved cards, transaction history and game results are kept in memory, so they reset when the app is closed.
- **Passwords are stored as plain text** in `users.csv`. 
- **Commas aren't allowed** in usernames, emails or passwords, because `users.csv` is comma-separated.
- **Leaving a live game early** (Back or the menu bar) leaves that game marked LIVE, and its bets stay pending. Use **Skip to Final** on the Markets screen to finish it and settle the bets.
- **Live betting is moneyline only.** Spread and total bets are only available before kickoff, on the Markets screen.
- **Some games may have no play-by-play data.** Pressing *Watch Live* on one of those shows "No play-by-play data for this game"; *Skip to Final* still works.
- **Spread direction is assumed.** The spread uses the nflverse convention, where a positive `spread_line` means the home team is favored.
- **The Results screen opens on the last finished game in the data file's order,** which may not be the game played most recently as shown in our disclaimer bullet in the feature section.
- **The live game window is fairly tall** (about 820 × 810 pixels). On small screens, maximize the window.
- **Communication within the application:** A flag to notify users that games have been placed on the past would be ideal.
