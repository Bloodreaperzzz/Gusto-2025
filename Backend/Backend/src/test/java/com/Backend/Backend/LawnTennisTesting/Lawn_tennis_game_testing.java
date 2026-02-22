package com.Backend.Backend.LawnTennisTesting;

import com.Backend.Backend.Models.Match_formats.Lawn_tennis.Game;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Lawn_tennis_game_testing {

    @Test
    void testInitialScore() {
        Game game = new Game();
        assertEquals("0-0", game.getScore());
    }
    @Test
    void testNormalProgression() throws Exception {
        Game game = new Game();

        game.winPoint(1);
        game.winPoint(1);
        game.winPoint(1);

        assertEquals("40-0", game.getScore());
    }
    @Test
    void testDeuce() throws Exception {
        Game game = new Game();

        for(int i=0;i<3;i++){
            game.winPoint(1);
            game.winPoint(2);
        }

        assertEquals("Deuce", game.getScore());
    }
    @Test
    void testGameWin() throws Exception {
        Game game = new Game();

        game.winPoint(1);
        game.winPoint(1);
        game.winPoint(1);
        game.winPoint(1);

        assertTrue(game.isGameOver());
        assertEquals(1, game.getWinner());
    }
    @Test
    void testAdvantageTeam1() throws Exception {
        Game game = new Game();

        // Reach deuce
        for(int i=0;i<3;i++){
            game.winPoint(1);
            game.winPoint(2);
        }

        assertEquals("Deuce", game.getScore());

        game.winPoint(1);

        assertEquals("Advantage Team 1", game.getScore());
    }
    @Test
    void testBackToDeuce() throws Exception {
        Game game = new Game();

        for(int i=0;i<3;i++){
            game.winPoint(1);
            game.winPoint(2);
        }

        game.winPoint(1); // Advantage 1
        game.winPoint(2); // Back to deuce

        assertEquals("Deuce", game.getScore());
    }
    @Test
    void testWinFromAdvantage() throws Exception {
        Game game = new Game();

        for(int i=0;i<3;i++){
            game.winPoint(1);
            game.winPoint(2);
        }

        game.winPoint(1); // Advantage
        game.winPoint(1); // Wins game

        assertTrue(game.isGameOver());
        assertEquals(1, game.getWinner());
    }
    @Test
    void testScoringAfterGameOverThrowsException() throws Exception {
        Game game = new Game();

        game.winPoint(1);
        game.winPoint(1);
        game.winPoint(1);
        game.winPoint(1);

        assertThrows(IllegalStateException.class, () -> {
            game.winPoint(1);
        });
    }
}
