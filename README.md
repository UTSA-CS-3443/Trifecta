# CS3443-004-Fall-2026-Trifecta

Trifecta is a JavaFX desktop app being developed for betting on NFL games with fake (virtual) money. Users can currently make an account and log in. Viewing games, placing bets, and tracking bets are planned.

CS 3443 Application Programming - Fall 2026 - UTSA

## Team Members

- Nathan Garcia - Project Manager
- Michael McDonnell - Tester/QA
- Joshua Moreno - Designer
- Mohamed Eljamal - Documentation
- Aidan da Costa - Communication Coordinator

## Features

- Sign up and log in
- Virtual wallet with a balance (model implemented; not connected to login)
- View upcoming NFL games (planned)
- Place bets and see potential winnings (models in progress; screen planned)
- See current and past bets (pending, won, lost, cancelled; screen planned)
- Profile page to change account info and add funds (planned)

## Screens

1. Login
2. Sign Up
3. Dashboard (graph + list of bets; planned)
4. Individual Bet page (planned)
5. Your Bets (planned)
6. Profile (planned)

## How to Run

1. Clone the repo
```
git clone https://github.com/UTSA-CS-3443/Trifecta.git
```
2. Open the project folder in IntelliJ as a Maven project and let it load the dependencies
3. Make sure you have a recent JDK set as the project SDK (JavaFX 25 needs JDK 23 or newer)
4. Run `TrifectaApplication.java` (`edu.utsa.cs3443.trifecta.TrifectaApplication`)

## Project Structure

- `src/main/java/edu/utsa/cs3443/trifecta/` - main app class and controllers
- `src/main/java/edu/utsa/cs3443/trifecta/modules/` - model classes (User, Better, Bet, BetManager, Games, Wallet, etc.)
- `src/main/resources/edu/utsa/cs3443/trifecta/` - Login and Sign Up FXML files, plus a leftover `hello-view.fxml`

We used MVC for the project. The model classes handle the users, bets, games and wallet, the FXML files are the views, and the controllers connect them. The betting screens are still in progress.

## Data

The planned NFL game data source is nfldata.org (2018-2022 seasons); the dataset is not included in the repo yet. User accounts are saved in `users.csv`.

## Notes

- Don't commit `users.csv` or your `.idea` folder; `users.csv` is not ignored, and only some `.idea` files are ignored
- Make your own branch and open a pull request into main
