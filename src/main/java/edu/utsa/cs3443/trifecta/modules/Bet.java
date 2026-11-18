package edu.utsa.cs3443.trifecta.modules;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

/**
 * A single bet a Better places on a Game.
 *
 * A bet is made of:
 *  - a type   (what is being bet on: moneyline, spread, total points, or a game stat)
 *  - a side   (HOME/AWAY for moneyline and spread, OVER/UNDER for everything else)
 *  - a line   (the number to beat, e.g. 2.5 touchdowns; ignored for moneyline)
 *  - a stake  (how much money was bet)
 *  - odds     (decimal odds, e.g. 1.85 means a $10 bet returns $18.50 if it wins)
 *
 * Call settle() to grade the bet against its game's final result.
 */
public class Bet {

    /** What the bet is on. */
    public enum BetType {
        MONEYLINE("to Win", false),
        SPREAD("Spread", false),
        TOTAL_POINTS("Total Points", true),
        TOUCHDOWNS("Touchdowns", true),
        INTERCEPTIONS("Interceptions", true),
        SACKS("Sacks", true),
        INCOMPLETIONS("Incompletions", true),
        RUSHING_YARDS("Rushing Yards", true);

        private final String label;
        private final boolean overUnder;

        BetType(String label, boolean overUnder) {
            this.label = label;
            this.overUnder = overUnder;
        }

        public String getLabel() { return label; }

        /** true if this type uses OVER/UNDER, false if it uses HOME/AWAY. */
        public boolean isOverUnder() { return overUnder; }
    }

    /** Which side of the bet the better picked. */
    public enum Side { HOME, AWAY, OVER, UNDER }

    /** Where the bet stands. PUSH = landed exactly on the line, stake is refunded. */
    public enum BetStatus { PENDING, WON, LOST, PUSH }

    private final String betId;
    private final Better better;
    private final Game game;
    private final BetType type;
    private final Side side;
    private final double line;
    private final double stake;
    private final double odds;
    private final LocalDateTime placedAt;
    private BetStatus status;
    private double payout;

    /**
     * Creates a new pending bet.
     *
     * @param line  the number to beat. For SPREAD, use the game's spread line as-is
     *              (expected home margin, see Game). Ignored for MONEYLINE.
     * @param stake amount bet, must be more than 0
     * @param odds  decimal odds, must be more than 1.0
     * @throws IllegalArgumentException if the side doesn't fit the type, or stake/odds are invalid
     */
    public Bet(Better better, Game game, BetType type, Side side, double line, double stake, double odds) {
        if (game == null || type == null || side == null) {
            throw new IllegalArgumentException("Game, type and side are required");
        }
        boolean sideIsOverUnder = (side == Side.OVER || side == Side.UNDER);
        if (type.isOverUnder() != sideIsOverUnder) {
            throw new IllegalArgumentException(type + " bets need "
                    + (type.isOverUnder() ? "OVER or UNDER" : "HOME or AWAY") + ", not " + side);
        }
        if (stake <= 0) {
            throw new IllegalArgumentException("Stake must be more than 0");
        }
        if (odds <= 1.0) {
            throw new IllegalArgumentException("Decimal odds must be more than 1.0");
        }

        this.betId = UUID.randomUUID().toString();
        this.better = better;
        this.game = game;
        this.type = type;
        this.side = side;
        this.line = (type == BetType.MONEYLINE) ? 0 : line;
        this.stake = stake;
        this.odds = odds;
        this.placedAt = LocalDateTime.now();
        this.status = BetStatus.PENDING;
        this.payout = 0;
    }

    /**
     * Grades the bet against the game's final result and sets the status.
     *
     * @return the amount to add back to the better's wallet:
     *         stake x odds if WON, the stake if PUSH, 0 if LOST
     * @throws IllegalStateException if the bet was already settled
     */
    public double settle() {
        if (status != BetStatus.PENDING) {
            throw new IllegalStateException("Bet " + betId + " is already settled (" + status + ")");
        }

        // How far the result landed from the line, from the HOME or OVER point of view.
        // Positive = HOME/OVER wins, negative = AWAY/UNDER wins, zero = push.
        double difference;
        if (type == BetType.MONEYLINE) {
            difference = game.getHomeMargin();
        } else if (type == BetType.SPREAD) {
            difference = game.getHomeMargin() - line;
        } else {
            difference = actualStat() - line;
        }

        if (difference == 0) {
            status = BetStatus.PUSH;
        } else {
            boolean homeOrOverWon = difference > 0;
            boolean pickedHomeOrOver = (side == Side.HOME || side == Side.OVER);
            status = (homeOrOverWon == pickedHomeOrOver) ? BetStatus.WON : BetStatus.LOST;
        }

        if (status == BetStatus.WON) {
            payout = roundToCents(stake * odds);
        } else if (status == BetStatus.PUSH) {
            payout = stake;
        } else {
            payout = 0;
        }
        return payout;
    }

    /** The game's actual number for over/under bet types. */
    private double actualStat() {
        switch (type) {
            case TOTAL_POINTS:
                return game.getTotalPoints();
            case TOUCHDOWNS:
                return game.getTouchdowns();
            case INTERCEPTIONS:
                return game.getInterceptions();
            case SACKS:
                return game.getSacks();
            case INCOMPLETIONS:
                return game.getIncompletions();
            case RUSHING_YARDS:
                return game.getRushingYards();
            default:
                throw new IllegalStateException(type + " is not an over/under bet");
        }
    }

    /** What the bet would pay back if it wins (stake included). */
    public double getPotentialPayout() {
        return roundToCents(stake * odds);
    }

    /** Payout minus stake. Negative if the bet lost. Only meaningful after settle(). */
    public double getProfit() {
        return status == BetStatus.PENDING ? 0 : roundToCents(payout - stake);
    }

    /**
     * Short text for the UI, e.g. "Over 2.5 Touchdowns", "PHI to Win", "PHI -7.5", "ATL +7.5".
     */
    public String getDescription() {
        String team = (side == Side.HOME) ? game.getHomeTeam() : game.getAwayTeam();

        if (type == BetType.MONEYLINE) {
            return team + " " + type.getLabel();
        }
        if (type == BetType.SPREAD) {
            // spreadLine is the home team's expected margin, so the home team's
            // betting line is its negative (favored by 7.5 = "-7.5").
            double teamLine = (side == Side.HOME) ? -line : line;
            return team + " " + (teamLine > 0 ? "+" : "") + formatLine(teamLine);
        }
        return (side == Side.OVER ? "Over " : "Under ") + formatLine(line) + " " + type.getLabel();
    }

    private static String formatLine(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    private static double roundToCents(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    public String getBetId() { return betId; }
    public Better getBetter() { return better; }
    public Game getGame() { return game; }
    public BetType getType() { return type; }
    public Side getSide() { return side; }
    public double getLine() { return line; }
    public double getStake() { return stake; }
    public double getOdds() { return odds; }
    public LocalDateTime getPlacedAt() { return placedAt; }
    public BetStatus getStatus() { return status; }
    public double getPayout() { return payout; }

    /** Prints the better's username only (printing the whole Better would loop forever). */
    @Override
    public String toString() {
        return "Bet{" + getDescription()
                + ", game=" + game.getMatchup() + " " + game.getSeason() + " wk" + game.getWeek()
                + ", stake=" + stake + ", odds=" + odds
                + ", status=" + status
                + ", better=" + (better == null ? "none" : better.getUserName())
                + "}";
    }
}