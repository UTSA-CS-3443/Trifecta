package edu.utsa.cs3443.trifecta.modules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BetManager {

    private String BETTER_FILENAME = "";
    private String GAMES_FILENAME = "";

    private ArrayList<Bet> bets;
    private ArrayList<Better> better;
    private ArrayList<Games> games;
    private int nextBetNumber;
    private int nextPaymentNumber = 1;

    public BetManager(ArrayList<Bet> bets, ArrayList<Better> better, ArrayList<Games> games) {
        this.bets = (bets != null) ? bets : new ArrayList<>();
        this.better = (better != null) ? better : new ArrayList<>();
        this.games = (games != null) ? games : new ArrayList<>();
        this.nextBetNumber = this.bets.size() + 1;
    }

    public void loadBetters(){
        loadBetters(BETTER_FILENAME);
    }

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

    public void loadGames(){
        loadGames(GAMES_FILENAME);
    }

    public void loadGames(String filename){
        for (String[] f : readCsv(filename)) {
            if (f.length < 7) {
                System.err.println("Skipping Game row: " + String.join(",", f));
                continue;
            }
            try {
                Games games = new Games(f[0], f[1], f[2], f[3], f[4], f[5], f[6]);
                if (f.length > 7 && !f[7].isEmpty()) {
                    games.updateGameStatus(GameStatus.valueOf(f[7].toUpperCase()));
                }
                addGames(games);
            }catch (NumberFormatException e){
                System.err.println("Skipping game with bad status " + String.join(",", f));
            }
        }
    }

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

    public void addBetter(Better better){
        if (better != null) {
            this.better.add(better);
        }
    }

    public void addGames(Games games){
        if (games != null) {
            this.games.add(games);
        }
    }

    public ArrayList<Better> getBetters() {
        return better;
    }

    public ArrayList<Games> getGames() {
        return games;
    }

    public ArrayList<Bet> getBets() {
        return bets;
    }

    public ArrayList<Games> findAvailableGames(){
        ArrayList<Games> availableGames = new ArrayList<>();
        for (Games games : games) {
            if (games.getGameStatus() == GameStatus.SCHEDULED){
                availableGames.add(games);
            }
        }
        return availableGames;
    }

    public Bet setupNewBet(Better better, Games games){
        if (better == null || games == null) {
            throw new IllegalArgumentException("Better and game are required.");
        }
        if (games.getGameStatus() != GameStatus.SCHEDULED) {
            throw new IllegalStateException("Bets can only be placed on scheduled games.");
        }
        Bet bet = new Bet("BET-" + nextBetNumber++, "0", "1.0");
        bet.setBetter(better);
        bet.setGames(games);
        return bet;
    }

    public boolean confirmBet(Bet bet) {
        if (bet == null || bet.getBetter() == null || bet.getGames() == null || bets.contains(bet)) {
            return false;
        }
        if (bet.getGames().getGameStatus() != GameStatus.SCHEDULED) {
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
        bet.retrievePaymentRecord(record);
        bet.placeBet();
        bets.add(bet);
        better.addBetToHistory(bet);
        return true;
    }

    public int settleBets(Games game) {
        if (game == null || game.getGameStatus() != GameStatus.COMPLETED) {
            throw new IllegalStateException("Game must be completed before settling bets.");
        }
        String winner = game.determineWinner();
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
            if (winner.equals("TIE")) {
                bet.updateStatus(BetStatus.CANCELLED);
                wallet.deposit(bet.calculateBetsPlaced());
            } else if (winner.equalsIgnoreCase(bet.getSelection())) {
                bet.updateStatus(BetStatus.WON);
                wallet.deposit(bet.calculatePotentialWinnings());
            } else {
                bet.updateStatus(BetStatus.LOST);
            }
            settled++;
        }
        return settled;
    }

}