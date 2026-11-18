package edu.utsa.cs3443.trifecta.modules;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Loads every game from src/main/resources/edu/utsa/cs3443/trifecta/data/games.csv.
 *
 * The file is read once, the first time any method is called, then kept in memory.
 * Columns are looked up by header name, so their order in the CSV doesn't matter.
 */
public final class GameDataLoader {

    private static final String GAMES_FILE = "/edu/utsa/cs3443/trifecta/data/games.csv";

    private static List<Game> allGames;

    private GameDataLoader() {
        // static helper, no instances
    }

    /** Every game, 2018-2022, in date order. */
    public static synchronized List<Game> getAllGames() {
        if (allGames == null) {
            allGames = Collections.unmodifiableList(readGames());
        }
        return allGames;
    }

    /** Every game in one season (regular season + playoffs). */
    public static List<Game> getGamesForSeason(int season) {
        List<Game> result = new ArrayList<>();
        for (Game game : getAllGames()) {
            if (game.getSeason() == season) {
                result.add(game);
            }
        }
        return result;
    }

    /** Every game in one week of one season. */
    public static List<Game> getGamesForWeek(int season, int week) {
        List<Game> result = new ArrayList<>();
        for (Game game : getAllGames()) {
            if (game.getSeason() == season && game.getWeek() == week) {
                result.add(game);
            }
        }
        return result;
    }

    /**
     * "Mystery season" mode: picks a random season (2018-2022) and returns the
     * regular-season games for the NFL week that matches today's date.
     * e.g. on Nov 17 it shows roughly Week 11 of a random season.
     *
     * Users can't tell which season they're betting on, as long as the UI
     * doesn't show the year, game date or game id.
     * In the off-season (or if the week doesn't exist that season), a random week is used.
     */
    public static List<Game> getMysteryWeek(LocalDate today, Random random) {
        List<Integer> seasons = new ArrayList<>();
        for (Game game : getAllGames()) {
            if (!seasons.contains(game.getSeason())) {
                seasons.add(game.getSeason());
            }
        }
        int season = seasons.get(random.nextInt(seasons.size()));

        int lastRegularWeek = 0;
        for (Game game : getGamesForSeason(season)) {
            if (!game.isPlayoff()) {
                lastRegularWeek = Math.max(lastRegularWeek, game.getWeek());
            }
        }

        // NFL seasons kick off around Sep 5-11; count weeks from Sep 5.
        int seasonYear = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        long daysIn = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(seasonYear, 9, 5), today);
        int week = (int) (daysIn / 7) + 1;
        if (week < 1 || week > lastRegularWeek) {
            week = random.nextInt(lastRegularWeek) + 1;
        }

        List<Game> result = new ArrayList<>();
        for (Game game : getGamesForWeek(season, week)) {
            if (!game.isPlayoff()) {
                result.add(game);
            }
        }
        return result;
    }

    /** "Pure random" mode: any games from any season/week. */
    public static List<Game> getRandomGames(int count, Random random) {
        List<Game> shuffled = new ArrayList<>(getAllGames());
        Collections.shuffle(shuffled, random);
        return new ArrayList<>(shuffled.subList(0, Math.min(count, shuffled.size())));
    }

    /** The game with this id (e.g. "2018_01_ATL_PHI"), or null if there isn't one. */
    public static Game findById(String gameId) {
        for (Game game : getAllGames()) {
            if (game.getGameId().equals(gameId)) {
                return game;
            }
        }
        return null;
    }

    private static List<Game> readGames() {
        InputStream stream = GameDataLoader.class.getResourceAsStream(GAMES_FILE);
        if (stream == null) {
            throw new IllegalStateException("Could not find " + GAMES_FILE
                    + " - check it is in src/main/resources/edu/utsa/cs3443/trifecta/data/");
        }

        List<Game> games = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return games;
            }
            Map<String, Integer> column = new HashMap<>();
            String[] headers = headerLine.split(",");
            for (int i = 0; i < headers.length; i++) {
                column.put(headers[i].trim(), i);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] v = line.split(",", -1);
                try {
                    games.add(new Game(
                            v[column.get("game_id")],
                            Integer.parseInt(v[column.get("season")]),
                            Integer.parseInt(v[column.get("week")]),
                            "POST".equals(v[column.get("season_type")]),
                            LocalDate.parse(v[column.get("game_date")]),
                            v[column.get("home_team")],
                            v[column.get("away_team")],
                            Integer.parseInt(v[column.get("home_score")]),
                            Integer.parseInt(v[column.get("away_score")]),
                            Double.parseDouble(v[column.get("spread_line")]),
                            Double.parseDouble(v[column.get("total_line")]),
                            Double.parseDouble(v[column.get("home_win_prob")]),
                            Integer.parseInt(v[column.get("touchdowns")]),
                            Integer.parseInt(v[column.get("interceptions")]),
                            Integer.parseInt(v[column.get("sacks")]),
                            Integer.parseInt(v[column.get("incompletions")]),
                            Integer.parseInt(v[column.get("rushing_yards")])));
                } catch (RuntimeException e) {
                    throw new IllegalStateException("Bad data on line " + lineNumber + " of games.csv: " + line, e);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + GAMES_FILE, e);
        }
        return games;
    }
}