package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class BetManagerTest {
    private ArrayList<Bet> bets;
    private ArrayList<Better> betters;
    private ArrayList<Games>  games;
    private BetManager manager;

    @BeforeEach
    public void setUp() {
        betters = new ArrayList<>();
        bets = new ArrayList<>();
        games = new ArrayList<>();
        manager = new BetManager(bets, betters, games);
    }

    private Better createBetter() {
        PaymentMethod card = new CreditCard("Test User","4111111111111111", "12/28");
        return new Better("01", "bobby", "abc@gmail.com", "pass", "12/25/2004", card);
    }

    private Games createGames() {
        return new Games("500", 2026, 1, "REG", "2026-09-10", "DAL", "PHI",
                0, 0, -3.5, 45.5, 0.55, 0, 0,
                0, 0, 0
        );
    }

    @Test
    void startsWithNoBets(){
        assertTrue(manager.getBets().isEmpty());
    }

    @Test
    void addBetterStoresBetter() {
        Better b = createBetter();
        manager.addBetter(b);
        assertTrue(betters.contains(b));
    }

    @Test
    void addGamesStoresGame() {
        Games g = createGames();
        manager.addGames(g);
        assertTrue(games.contains(g));
    }

    @Test
    void setupNewBetsReturnsBet() {
        Bet bet = manager.setupNewBet(createBetter(), createGames());
        assertNotNull(bet);
    }

    @Test
    void newBetStartsPending() {
        Bet bet = manager.setupNewBet(createBetter(), createGames());
        assertEquals(BetStatus.PENDING, bet.getBetStatus());
    }

    @Test
    void setupNewBetsAddsToBetList() {
        int before = manager.getBets().size();
        Bet bet = manager.setupNewBet(createBetter(), createGames());
        assertEquals(before + 1, manager.getBets().size());
        assertTrue(manager.getBets().contains(bet));
    }

    @Test
    void eachNewBetGetsDifferentID() {
        Bet a = manager.setupNewBet(createBetter(), createGames());
        Bet b = manager.setupNewBet(createBetter(), createGames());
        assertNotEquals(a.getBetID(), b.getBetID());
    }

    @Test
    void findAvailableGamesReturnsOnlyAvailable() {
        Games open = createGames();
        Games done = createGames();
        done.updateGameStatus(GameStatus.COMPLETED);

        manager.addGames(open);
        manager.addGames(done);

        ArrayList<Games> available = manager.findAvailableGames();

        assertEquals(1, available.size());
        assertTrue(available.contains(open));
        assertFalse(available.contains(done));
    }

}
