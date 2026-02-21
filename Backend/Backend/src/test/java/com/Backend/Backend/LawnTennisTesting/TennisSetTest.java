package com.Backend.Backend.LawnTennisTesting;

import com.Backend.Backend.Models.Match_formats.Lawn_tennis.Lawn_Tennis_match;
import com.Backend.Backend.Models.Match_formats.Lawn_tennis.Tennis_set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TennisSetTest {

    @Test
    void testSetCreation() {
        Tennis_set set = new Tennis_set();
        assertEquals(0, set.getTeam1games());
        assertEquals(0, set.getTeam2games());
        assertFalse(set.isSetOver());
    }

    @Test
    void testManualScore() {
        Tennis_set set = new Tennis_set();

        set.setTeam1games(6);
        set.setTeam2games(4);

        assertEquals(6, set.getTeam1games());
        assertEquals(4, set.getTeam2games());
    }
    @Test
    void testScoreUpdateMultipleTimes() {
        Tennis_set set = new Tennis_set();

        set.setTeam1games(2);
        set.setTeam2games(1);

        set.setTeam1games(3);
        set.setTeam2games(2);

        assertEquals(3, set.getTeam1games());
        assertEquals(2, set.getTeam2games());
    }
    @Test
    void testManualSetScoreInsideMatch() {
        Lawn_Tennis_match match = new Lawn_Tennis_match(3);

        Tennis_set set1 = new Tennis_set();
        set1.setTeam1games(6);
        set1.setTeam2games(3);

        match.getSingles_set().set(0, set1);

        assertEquals(6, match.getSingles_set().get(0).getTeam1games());
        assertEquals(3, match.getSingles_set().get(0).getTeam2games());
    }
}