package com.Backend.Backend.RepositoryTest;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Match_formats.Basketball.Basketball_match;
import com.Backend.Backend.Repository.MatchRepository;
import com.Backend.Backend.Models.Enums.MatchStatus; // Added import
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
public class Basketball_match_test {

    @Autowired
    private MatchRepository matchRepository;

    @BeforeEach
    void clean() {
        matchRepository.deleteAll();
    }

    // ─── startMatch() tests ───────────────────────────────────────────────────

    @Test
    void testStartMatchSetsCorrectQuarterAndStatus() {
        Basketball_match match = createMatch();
        match.startMatch();

        assertEquals(1, match.getCurrentQuarter());
        assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
    }

    @Test
    void testCannotStartMatchTwice() {
        Basketball_match match = createMatch();
        match.startMatch();
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    @Test
    void testCannotStartMatchWithWrongStatus() {
        Basketball_match match = createMatch();
        match.setStatus(MatchStatus.IN_PROGRESS);
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    // ─── addPoints() tests ────────────────────────────────────────────────────

    @Test
    void testAddOnePoint() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 1);
        assertEquals(1, match.getScoreA());
    }

    @Test
    void testAddTwoPoints() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 2);
        assertEquals(2, match.getScoreA());
    }

    @Test
    void testAddThreePoints() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 3);
        assertEquals(3, match.getScoreA());
    }

    @Test
    void testAddPointsTeamB() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_B", 2);
        assertEquals(2, match.getScoreB());
    }

    @Test
    void testInvalidPointsThrows() {
        Basketball_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class,
                () -> match.addPoints("IIT_K", 0));
        assertThrows(IllegalArgumentException.class,
                () -> match.addPoints("IIT_K", 4));
    }

    @Test
    void testInvalidTeamIdThrows() {
        Basketball_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class,
                () -> match.addPoints("INVALID_TEAM", 2));
    }

    @Test
    void testCannotAddPointsBeforeStart() {
        Basketball_match match = createMatch();
        assertThrows(IllegalStateException.class,
                () -> match.addPoints("IIT_K", 2));
    }

    // ─── nextQuarter() tests ──────────────────────────────────────────────────

    @Test
    void testNextQuarterAdvances() {
        Basketball_match match = createStartedMatch();
        match.nextQuarter();
        assertEquals(2, match.getCurrentQuarter());
    }

    @Test
    void testCannotAdvancePastQ4WithoutOvertime() {
        Basketball_match match = createStartedMatch();
        match.setCurrentQuarter(4);
        assertThrows(IllegalStateException.class, match::nextQuarter);
    }

    @Test
    void testCanAdvanceQuarterDuringOvertime() {
        Basketball_match match = createStartedMatch();
        match.setCurrentQuarter(4);
        match.setOvertime(true);
        match.nextQuarter();
        assertEquals(5, match.getCurrentQuarter());
    }

    // ─── finalizeMatch() tests ────────────────────────────────────────────────

    @Test
    void testFinalizeMatchTeamAWins() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 3);
        match.finalizeMatch();

        assertEquals(MatchStatus.COMPLETED, match.getStatus());
        assertEquals("IIT_K", match.getWinnerTeamID());
    }

    @Test
    void testFinalizeMatchTeamBWins() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_B", 3);
        match.finalizeMatch();

        assertEquals(MatchStatus.COMPLETED, match.getStatus());
        assertEquals("IIT_B", match.getWinnerTeamID());
    }

    @Test
    void testFinalizeTiedMatchGoesToOvertime() {
        Basketball_match match = createStartedMatch();
        // scores are 0-0, tied
        match.finalizeMatch();

        assertTrue(match.isOvertime());
        assertEquals(2, match.getCurrentQuarter());
        assertNull(match.getWinnerTeamID());
        assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
    }

    @Test
    void testFinalizeOvertimeTiedExtendsOT() {
        Basketball_match match = createStartedMatch();
        match.setOvertime(true);
        match.setCurrentQuarter(5);
        // scores still tied 0-0
        match.finalizeMatch();

        assertEquals(6, match.getCurrentQuarter());
        assertNull(match.getWinnerTeamID());
        assertEquals(MatchStatus.IN_PROGRESS, match.getStatus());
    }

    @Test
    void testFinalizeOvertimeWithWinner() {
        Basketball_match match = createStartedMatch();
        match.setOvertime(true);
        match.setCurrentQuarter(5);
        match.addPoints("IIT_K", 3); // break the tie
        match.finalizeMatch();

        assertEquals(MatchStatus.COMPLETED, match.getStatus());
        assertEquals("IIT_K", match.getWinnerTeamID());
    }

    @Test
    void testCannotFinalizeCompletedMatch() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 2);
        match.finalizeMatch();
        assertThrows(IllegalStateException.class, match::finalizeMatch);
    }

    // ─── correctScore() tests ─────────────────────────────────────────────────

    @Test
    void testCorrectScoreUpdates() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 2);
        match.correctScore(10, 8);

        assertEquals(10, match.getScoreA());
        assertEquals(8, match.getScoreB());
    }

    @Test
    void testCorrectScoreBlockedOnCompletedMatch() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 2);
        match.finalizeMatch();
        assertThrows(IllegalStateException.class,
                () -> match.correctScore(5, 3));
    }

    @Test
    void testCorrectScoreNegativeThrows() {
        Basketball_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class,
                () -> match.correctScore(-1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> match.correctScore(0, -1));
    }

    // ─── persistence test ─────────────────────────────────────────────────────

    @Test
    void testSaveAndRetrieveFromMongoDB() {
        Basketball_match match = createStartedMatch();
        match.addPoints("IIT_K", 3);
        match.addPoints("IIT_K", 2);
        match.addPoints("IIT_B", 2);
        match.finalizeMatch();

        matchRepository.save(match);

        Basketball_match retrieved = (Basketball_match) matchRepository
                .findById(match.getId())
                .orElseThrow();

        assertEquals(MatchStatus.COMPLETED, retrieved.getStatus());
        assertEquals("IIT_K", retrieved.getWinnerTeamID());
        assertEquals(5, retrieved.getScoreA());
        assertEquals(2, retrieved.getScoreB());
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private Basketball_match createMatch() {
        Basketball_match match = new Basketball_match();
        match.setTeamAId("IIT_K");
        match.setTeamBId("IIT_B");
        match.setStatus(MatchStatus.NOT_STARTED);
        match.setStartTime(LocalDateTime.now());
        return match;
    }

    private Basketball_match createStartedMatch() {
        Basketball_match match = createMatch();
        match.startMatch();
        return match;
    }
}