package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class BetTest {
    private Bet newBet() {
        return new Bet("B001", "25.00", "2.5");
    }

    @Test
    void newBetIsPending() {
        assertEquals(BetStatus.PENDING, newBet().getBetStatus());
    }

    @Test
    void canMarkWon() {
        Bet bet = newBet();
        bet.updateStatus(BetStatus.WON);
        assertEquals(BetStatus.WON, bet.getBetStatus());
    }

    @Test
    void canMarkLost() {
        Bet bet = newBet();
        bet.updateStatus(BetStatus.LOST);
        assertEquals(BetStatus.LOST, bet.getBetStatus());
    }

    @Test
    void canCancelPendingBet() {
        Bet bet = newBet();
        bet.updateStatus(BetStatus.CANCELLED);
        assertEquals(BetStatus.CANCELLED, bet.getBetStatus());
    }

    @Test
    void nullStatusRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> newBet().updateStatus(null));
    }

    @Test
    void settledBetCannotChange() {
        Bet bet = newBet();
        bet.updateStatus(BetStatus.WON);
        assertThrows(IllegalStateException.class,
                () -> bet.updateStatus(BetStatus.LOST));
    }
}
