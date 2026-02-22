package com.Backend.Backend.RepositoryTest;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Match_formats.Volleyball.Volleyball_match;
import com.Backend.Backend.Models.Match_formats.Volleyball.VolleyballSet;
import com.Backend.Backend.Repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
public class Volleyball_match_test {

    @Autowired
    private MatchRepository matchRepository;

    @BeforeEach
    void clean() {
        matchRepository.deleteAll();
    }

    // ─── startMatch() tests ───────────────────────────────────────────────────

    @Test
    void testStartMatchInitializesFirstSet() {
        Volleyball_match match = createMatch();
        match.startMatch();

        assertEquals("IN_PROGRESS", match.getStatus());
        assertEquals(1, match.getSets().size());
        assertEquals(1, match.getSets().get(0).getSetNumber());
        assertFalse(match.getSets().get(0).isFinished());
    }

    @Test
    void testCannotStartMatchTwice() {
        Volleyball_match match = createStartedMatch();
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    // ─── addPoint() and Set Completion tests ──────────────────────────────────

    @Test
    void testAddPointIncrementsScore() {
        Volleyball_match match = createStartedMatch();
        match.addPoint("TEAM_ALPHA");
        assertEquals(1, match.getSets().get(0).getScoreA());
    }

    @Test
    void testSetWinsAtTwentyFiveWithTwoPointLead() {
        Volleyball_match match = createStartedMatch();
        // Reach 24-24
        for (int i = 0; i < 24; i++) {
            match.addPoint("TEAM_ALPHA");
            match.addPoint("TEAM_BETA");
        }

        match.addPoint("TEAM_ALPHA"); // 25-24
        assertFalse(match.getSets().get(0).isFinished(), "Set should continue at 25-24 (need 2 point lead)");

        match.addPoint("TEAM_ALPHA"); // 26-24
        assertTrue(match.getSets().get(0).isFinished());
        assertEquals(1, match.getSetsWonA());
        assertEquals(2, match.getSets().size(), "Should automatically start Set 2");
    }

    @Test
    void testFifthSetTargetIsFifteen() {
        Volleyball_match match = createMatch();
        match.setKnockout(true); // Must be set BEFORE startMatch
        match.startMatch();

        // 1. Team A wins 2 sets (Sets 1 and 2)
        winSet(match, "TEAM_ALPHA");
        winSet(match, "TEAM_ALPHA");

        // 2. Team B wins 2 sets (Sets 3 and 4)
        winSet(match, "TEAM_BETA");
        winSet(match, "TEAM_BETA");

        // Now it should be 2-2, and Set 5 should exist
        assertEquals(5, match.getSets().size(), "Match should have progressed to the 5th set");
        assertEquals(5, match.getSets().get(4).getSetNumber());

        // 3. Play 5th set (Target 15)
        // Simulate points up to 14-14
        for (int i = 0; i < 14; i++) {
            match.addPoint("TEAM_ALPHA");
            match.addPoint("TEAM_BETA");
        }

        match.addPoint("TEAM_ALPHA"); // 15-14
        assertFalse(match.getSets().get(4).isFinished());

        match.addPoint("TEAM_ALPHA"); // 16-14
        assertTrue(match.getSets().get(4).isFinished());
        assertEquals("COMPLETED", match.getStatus());
        assertEquals("TEAM_ALPHA", match.getWinnerTeamID());
    }

    // ─── correctSetScore() tests ──────────────────────────────────────────────

    @Test
    void testCorrectSetScoreUpdatesActiveSet() {
        Volleyball_match match = createStartedMatch();
        match.addPoint("TEAM_ALPHA");
        match.correctSetScore(1, 10, 15);

        assertEquals(10, match.getSets().get(0).getScoreA());
        assertEquals(15, match.getSets().get(0).getScoreB());
    }

    // ─── Persistence test ─────────────────────────────────────────────────────

    @Test
    void testSaveAndRetrieveFromMongoDB() {
        Volleyball_match match = createStartedMatch();
        match.addPoint("TEAM_ALPHA");
        match.addPoint("TEAM_ALPHA");

        matchRepository.save(match);

        Match retrieved = matchRepository.findById(match.getId()).orElseThrow();
        assertTrue(retrieved instanceof Volleyball_match);

        Volleyball_match vRetrieved = (Volleyball_match) retrieved;
        assertEquals(1, vRetrieved.getSets().size());
        assertEquals(2, vRetrieved.getSets().get(0).getScoreA());
        assertEquals("IN_PROGRESS", vRetrieved.getStatus());
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Volleyball_match createMatch() {
        Volleyball_match match = new Volleyball_match();
        match.setTeamAId("TEAM_ALPHA");
        match.setTeamBId("TEAM_BETA");
        match.setStatus("NOT_STARTED");
        match.setStartTime(LocalDateTime.now());
        return match;
    }

    private Volleyball_match createStartedMatch() {
        Volleyball_match match = createMatch();
        match.startMatch();
        return match;
    }

    /**
     * Corrected Helper: Focuses on the currently active set specifically
     */
    private void winSet(Volleyball_match match, String winnerId) {
        // Capture the specific set we want to finish
        int currentSetIndex = match.getSets().size() - 1;
        VolleyballSet currentSet = match.getSets().get(currentSetIndex);

        // Add points ONLY until this specific set object reports it is finished
        while (!currentSet.isFinished()) {
            match.addPoint(winnerId);
        }
    }
}