package edu.utsa.cs3443.trifecta.modules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BetManager {

    /**
     * One shared BetManager for the whole app, so every screen sees the same bets.
     */
    private static BetManager instance;

    public static BetManager getInstance() {
        if (instance == null) {
            instance = new BetManager(null, null, Games.getAllGames());
        }
        return instance;
    }

    /**
     * Attributes for the BetManager Class
     */
    private String BETTER_FILENAME = "";
    private String GAMES_FILENAME = Games.DEFAULT_GAMES_FILE;
    private ArrayList<Bet> bets;
    private ArrayList<Better> better;
    private ArrayList<Games> games;
    private int nextBetNumber;
    private int nextPaymentNumber = 1;

    /**
     * Constructor for BetManager Class
     * @param bets
     * @param better
     * @param games
     */
    public BetManager(ArrayList<Bet> bets, ArrayList<Better> better, ArrayList<Games> games) {
        this.bets = (bets != null) ? bets : new ArrayList<>();
        this.better = (better != null) ? better : new ArrayList<>();
        this.games = (games != null) ? games : new ArrayList<>();
        this.nextBetNumber = this.bets.size() + 1;
    }

    /**
     * A load betters function
     */
    public void loadBetters(){
        loadBetters(BETTER_FILENAME);
    }

    /**
     * A load better function that loads all betters as well as checks to see if betters are correctly placed
     * if not will send a system error and skip to the next better
     * @param filename
     */
    public void loadBetters(String filename){
        for (String[] f : readCsv(filename)) {
            if (f.length < 6) {
                System.err.println("Skipping Better row: " + String.join(",", f));
                continue;
            }
            try {
                Better better = new Better(f[0], f[1], f[2], f[3], f[4], null);
                better.getWallet().deposit(Double.parseDouble(f[5]));
                addBetter(better);
            }catch (NumberFormatException e){
                System.err.println("Skipping better with no balance/bad balance " + String.join(",", f));
            }
        }
    }

    /**
     * Loads games from data/gamefile.csv.
     */
    public void loadGames(){
        loadGames(GAMES_FILENAME);
    }

    /**
     * Loads games from the given CSV. Parsing lives in Games so the column layout is in one place.
     */
    public void loadGames(String filename){
        for (Games game : Games.loadGames(filename)) {
            addGames(game);
        }
    }

    /**
     * Function to read the CSV file
     * @param filename
     * @return
     */
    private static ArrayList<String[]> readCsv(String filename){
        ArrayList<String[]> rows = new ArrayList<>();
        try{
            List<String> lines = Files.readAllLines(Paths.get(filename));
            for (int i=1; i<lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] fields = line.split(",", -1);
                for (int j = 0; j < fields.length; j++) {
                    fields[j] = fields[j].trim();
                }
                rows.add(fields);
            }
        } catch (IOException e){
            throw new UncheckedIOException("Could not read " + filename, e);
        }
        return rows;
    }

    /**
     * Function to add betters to CSV file
     * @param better
     */
    public void addBetter(Better better){
        if (better != null) {
            this.better.add(better);
        }
    }

    /**
     * Function to add games to CSV file if need be
     * @param games
     */
    public void addGames(Games games){
        if (games != null) {
            this.games.add(games);
        }
    }

    /**
     * Getters
     * @return
     */
    public ArrayList<Better> getBetters() {
        return better;
    }

    public ArrayList<Games> getGames() {
        return games;
    }

    public ArrayList<Bet> getBets() {
        return bets;
    }

    /**
     * Games that can still be bet on: not started yet, or being played live.
     */
    public static boolean isOpenForBetting(Games game) {
        return game != null && (game.getGameStatus() == GameStatus.SCHEDULED
                || game.getGameStatus() == GameStatus.IN_PROGRESS);
    }

    /**
     * Function to read CSV file to find available games
     * @return
     */
    public ArrayList<Games> findAvailableGames(){
        ArrayList<Games> availableGames = new ArrayList<>();
        for (Games games : games) {
            if (games.getGameStatus() == GameStatus.SCHEDULED){
                availableGames.add(games);
            }
        }
        return availableGames;
    }

    /**
     * One better's bets on one game (used by the live game screen)
     */
    public ArrayList<Bet> findBets(Better better, Games game) {
        ArrayList<Bet> found = new ArrayList<>();
        for (Bet bet : bets) {
            if (bet.getBetter() == better && bet.getGames() != null
                    && bet.getGames().getGamesID().equals(game.getGamesID())) {
                found.add(bet);
            }
        }
        return found;
    }

    /**
     * Function to allow use to set up new bets for games
     * @param better
     * @param games
     * @return
     */
    public Bet setupNewBet(Better better, Games games){
        // (fixed: this used to throw when both WERE given)
        if (better == null || games == null) {
            throw new IllegalArgumentException("Better and game are required.");
        }
        if (!isOpenForBetting(games)) {
            throw new IllegalStateException("Betting is closed for this game.");
        }
        Bet bet = new Bet("BET-" + nextBetNumber++, "0", "1.0");
        bet.setBetter(better);
        bet.setGames(games);
        bets.add(bet);
        return bet;
    }

    /**
     * Function to check whether a bet is valid and can be paid for from better
     * @param bet
     * @return
     */
    public boolean confirmBet(Bet bet) {
        if (bet == null || bet.getBetter() == null || bet.getGames() == null || bets.contains(bet)) {
            return false;
        }
        if (!isOpenForBetting(bet.getGames())) {
            return false;
        }
        if (bet.getSelection() == null || bet.getSelection().trim().isEmpty()) {
            return false;
        }
        double stake = bet.calculateBetsPlaced();
        if (stake <= 0) {
            return false;
        }

        Better better = bet.getBetter();
        PaymentMethod method = better.getPaymentMethod();
        if (!method.processPayment(stake)) {
            return false;
        }

        PaymentRecord record = new PaymentRecord("PAY-" + nextPaymentNumber++, stake,
                LocalDateTime.now(), true, method);
        record.setDescription("Bet: " + MarketOption.describe(bet.getSelection()));
        bet.retrievePaymentRecord(record);
        bet.placeBet();
        bets.add(bet);
        better.addBetToHistory(bet);
        better.getWallet().log("Bet: " + MarketOption.describe(bet.getSelection()), -stake, method, true);
        return true;
    }

    /**
     * One-step helper used by the screens: sets up, fills in and confirms a bet.
     * Throws IllegalStateException with a message the screen can show if it fails.
     */
    public Bet placeBet(Better better, Games game, MarketOption option, double stake) {
        if (stake <= 0) {
            throw new IllegalStateException("Enter a stake greater than $0.");
        }
        if (better.getPaymentMethod() instanceof Wallet
                && !better.getWallet().hasSufficientFunds(stake)) {
            throw new IllegalStateException("Not enough money in your wallet. Add funds on the Wallet screen.");
        }
        Bet bet = setupNewBet(better, game);
        bet.updateBetsPlaced(String.format("%.2f", stake));
        bet.updateBetOdds(String.valueOf(option.getOdds()));
        bet.setSelection(option.getSelection());
        if (!confirmBet(bet)) {
            throw new IllegalStateException("The payment did not go through.");
        }
        return bet;
    }

    /**
     * Function that determines whether to settle the bet or not depending on the games' outcome. Also handles
     * what to do in the event of a tie game or a push (stake refunded)
     * @param game
     * @return number of bets settled
     */
    public int settleBets(Games game) {
        if (game == null || game.getGameStatus() != GameStatus.COMPLETED) {
            throw new IllegalStateException("Game must be completed before settling bets.");
        }
        String winner = game.determineWinner();
        // Must match the string Games.determineWinner() actually returns.
        if (winner.equals("UNDETERMINED")) {
            throw new IllegalStateException("Game result could not be determined.");
        }

        int settled = 0;
        for (Bet bet : bets) {
            if (bet.getBetStatus() != BetStatus.PENDING
                    || !bet.getGames().getGamesID().equals(game.getGamesID())) {
                continue;
            }
            Wallet wallet = bet.getBetter().getWallet();
            String pick = MarketOption.describe(bet.getSelection());
            BetStatus result = MarketOption.result(bet.getSelection(), game);

            if (result == BetStatus.CANCELLED) {
                bet.updateStatus(BetStatus.CANCELLED);
                wallet.deposit(bet.calculateBetsPlaced());
                wallet.log("Refund (push): " + pick, bet.calculateBetsPlaced(), null, true);
            } else if (result == BetStatus.WON) {
                bet.updateStatus(BetStatus.WON);
                wallet.deposit(bet.calculatePotentialWinnings());
                wallet.log("Winnings: " + pick, bet.calculatePotentialWinnings(), null, true);
            } else {
                bet.updateStatus(BetStatus.LOST);
            }
            settled++;
        }
        return settled;
    }

}
