package edu.utsa.cs3443.trifecta.modules;

import java.util.ArrayList;

/**
 * One thing a user can bet on for a game, e.g. "PHI to win @ 1.45",
 * "ATL +4.0 @ 1.91" or "Over 44.5 @ 1.91".
 *
 * A Bet stores the market as its "selection" string so BetManager can settle it later:
 *   ML:PHI            -> PHI wins the game (moneyline)
 *   SPREAD:PHI:-4.0   -> PHI wins by more than 4 (or ATL:+4.0 -> ATL loses by less than 4)
 *   TOTAL:OVER:44.5   -> combined points over 44.5
 * A plain team name like "PHI" (older bets) is treated as a moneyline bet.
 *
 * Odds are decimal: a $10 bet at 1.91 returns $19.10 if it wins.
 */
public class MarketOption {

    public enum Type {
        MONEYLINE,
        SPREAD,
        TOTAL
    }

    /** Odds for spread and total bets (same as -110 in American odds). */
    public static final double STANDARD_ODDS = 1.91;

    /**
     * Attributes for MarketOption Class
     */
    private Type type;
    private String selection;
    private double odds;

    /**
     * Constructor for MarketOption Class
     */
    public MarketOption(Type type, String selection, double odds) {
        this.type = type;
        this.selection = selection;
        this.odds = odds;
    }

    // ---------------------------------------------------------------
    // Building the markets for a game
    // ---------------------------------------------------------------

    /**
     * Pre-game markets: moneyline for each team, the spread, and the total.
     *
     * Spread uses the nflverse convention: a POSITIVE spread_line means the HOME team
     * is favored by that many points. (If your data is the other way, flip the sign below.)
     */
    public static ArrayList<MarketOption> forGame(Games game) {
        ArrayList<MarketOption> list = new ArrayList<>();
        String away = game.getAwayTeam();
        String home = game.getHomeTeam();
        double homeProb = game.getHomeWinProb();

        list.add(moneyline(away, LiveGame.decimalOdds(1.0 - homeProb)));
        list.add(moneyline(home, LiveGame.decimalOdds(homeProb)));

        double spread = game.getSpreadLine();
        list.add(new MarketOption(Type.SPREAD, "SPREAD:" + away + ":" + (spread), STANDARD_ODDS));
        list.add(new MarketOption(Type.SPREAD, "SPREAD:" + home + ":" + (-spread), STANDARD_ODDS));

        double total = game.getTotalLine();
        list.add(new MarketOption(Type.TOTAL, "TOTAL:OVER:" + total, STANDARD_ODDS));
        list.add(new MarketOption(Type.TOTAL, "TOTAL:UNDER:" + total, STANDARD_ODDS));
        return list;
    }

    /**
     * A moneyline market for one team at the given odds (used for live betting too).
     */
    public static MarketOption moneyline(String team, double odds) {
        return new MarketOption(Type.MONEYLINE, "ML:" + team, odds);
    }

    // ---------------------------------------------------------------
    // Settling
    // ---------------------------------------------------------------

    /**
     * Decides how a selection did in a completed game.
     * Returns WON, LOST, or CANCELLED for a tie/push (the stake is refunded).
     */
    public static BetStatus result(String selection, Games game) {
        int home = game.getHomeScore();
        int away = game.getAwayScore();
        String[] p = selection.split(":");

        try {
            switch (p[0]) {
                case "ML":
                    return moneylineResult(p[1], game);

                case "SPREAD": {
                    String team = p[1];
                    double line = Double.parseDouble(p[2]);
                    int margin = team.equalsIgnoreCase(game.getHomeTeam()) ? home - away : away - home;
                    return compare(margin + line, 0);
                }

                case "TOTAL": {
                    double line = Double.parseDouble(p[2]);
                    int points = home + away;
                    return p[1].equals("OVER") ? compare(points, line) : compare(line, points);
                }

                default:
                    // older bets stored just the team name
                    return moneylineResult(selection, game);
            }
        } catch (RuntimeException e) {
            System.err.println("Could not settle selection '" + selection + "': " + e.getMessage());
            return BetStatus.CANCELLED;
        }
    }

    private static BetStatus moneylineResult(String team, Games game) {
        String winner = game.determineWinner();
        if (winner.equals("TIE")) {
            return BetStatus.CANCELLED;
        }
        return winner.equalsIgnoreCase(team) ? BetStatus.WON : BetStatus.LOST;
    }

    /** a > b -> WON, a < b -> LOST, equal -> CANCELLED (push) */
    private static BetStatus compare(double a, double b) {
        if (a > b) return BetStatus.WON;
        if (a < b) return BetStatus.LOST;
        return BetStatus.CANCELLED;
    }

    // ---------------------------------------------------------------
    // Display
    // ---------------------------------------------------------------

    /**
     * Readable name for a selection string, e.g. "ATL +4.0" or "PHI to win".
     */
    public static String describe(String selection) {
        if (selection == null) return "";
        String[] p = selection.split(":");
        try {
            switch (p[0]) {
                case "ML":
                    return p[1] + " to win";
                case "SPREAD":
                    return p[1] + " " + formatLine(Double.parseDouble(p[2]));
                case "TOTAL":
                    return (p[1].equals("OVER") ? "Over " : "Under ") + p[2] + " pts";
                default:
                    return selection + " to win";
            }
        } catch (RuntimeException e) {
            return selection;
        }
    }

    /** +4.0 / -4.0 / PK */
    public static String formatLine(double line) {
        if (line == 0) return "PK";
        return String.format("%+.1f", line);
    }

    /**
     * Getters
     */
    public Type getType() {
        return type;
    }

    public String getSelection() {
        return selection;
    }

    public double getOdds() {
        return odds;
    }

    public String getLabel() {
        return describe(selection);
    }

    /** What shows in the markets list */
    @Override
    public String toString() {
        String kind = type == Type.MONEYLINE ? "Moneyline" : type == Type.SPREAD ? "Spread" : "Total";
        return String.format("%-10s %-18s @ %.2f", kind, getLabel(), odds);
    }
}
