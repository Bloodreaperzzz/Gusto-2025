package com.Backend.Backend.RepositoryTest;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Match_formats.Football.Football_match;
import com.Backend.Backend.Repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
public class Football_match_test {

    @Autowired
    private MatchRepository matchRepository;

    @BeforeEach
    void clean() {
        matchRepository.deleteAll();
    }

    // ─── startMatch() tests ───────────────────────────────────────────────────

    @Test
    void testStartMatchSetsCorrectPhaseAndStatus() {
        Football_match match = createMatch();
        match.startMatch();

        assertEquals(Football_match.MatchPhase.FIRST_HALF, match.getCurrentPhase());
        assertEquals("IN_PROGRESS", match.getStatus());
    }

    @Test
    void testCannotStartMatchTwice() {
        Football_match match = createStartedMatch();
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    // ─── Phase Progression tests ─────────────────────────────────────────────

    @Test
    void testAdvancePhaseProgression() {
        Football_match match = createStartedMatch(); // FIRST_HALF
        match.advancePhase();
        assertEquals(Football_match.MatchPhase.HALF_TIME, match.getCurrentPhase());
        match.advancePhase();
        assertEquals(Football_match.MatchPhase.SECOND_HALF, match.getCurrentPhase());
    }

    @Test
    void testCannotAdvanceFromSecondHalfUsingManualMethod() {
        Football_match match = createStartedMatch();
        match.advancePhase(); // To Half Time
        match.advancePhase(); // To Second Half
        assertThrows(IllegalStateException.class, match::advancePhase);
    }

    // ─── recordGoal() tests ───────────────────────────────────────────────────

    @Test
    void testRecordGoalIncrementsScore() {
        Football_match match = createStartedMatch();
        match.recordGoal("TEAM_ALPHA");
        assertEquals(1, match.getGoalsA());
    }

    @Test
    void testCannotRecordGoalDuringHalfTime() {
        Football_match match = createStartedMatch();
        match.advancePhase(); // Move to HALF_TIME
        assertThrows(IllegalStateException.class, () -> match.recordGoal("TEAM_ALPHA"));
    }

    @Test
    void testInvalidTeamIdThrows() {
        Football_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class, () -> match.recordGoal("INVALID_TEAM"));
    }

    // ─── Knockout Logic & State Machine ──────────────────────────────────────

    @Test
    void testKnockoutProgressionToExtraTime() {
        Football_match match = createMatch();
        match.setKnockout(true);
        match.startMatch();
        match.advancePhase(); // HALF_TIME
        match.advancePhase(); // SECOND_HALF

        // 1-1 Draw
        match.recordGoal("TEAM_ALPHA");
        match.recordGoal("TEAM_BETA");

        match.finalizeMatch();
        assertEquals(Football_match.MatchPhase.EXTRA_TIME, match.getCurrentPhase());
        assertEquals("IN_PROGRESS", match.getStatus()); // Still in progress because ET is needed
    }

    @Test
    void testExtraTimeWinnerSkipsPenalties() {
        Football_match match = createMatchInPhase(Football_match.MatchPhase.EXTRA_TIME, true);
        match.setGoalsA(1);
        match.setGoalsB(1);

        match.recordGoal("TEAM_ALPHA"); // 2-1
        match.finalizeMatch();

        assertEquals(Football_match.MatchPhase.FULL_TIME, match.getCurrentPhase());
        assertEquals("COMPLETED", match.getStatus());
        assertEquals("TEAM_ALPHA", match.getWinnerTeamID());
    }

    @Test
    void testPenaltyShootoutFlow() {
        Football_match match = createMatchInPhase(Football_match.MatchPhase.EXTRA_TIME, true);
        match.setGoalsA(1);
        match.setGoalsB(1);

        match.finalizeMatch(); // Ends ET in draw -> moves to PENALTY
        assertEquals(Football_match.MatchPhase.PENALTY, match.getCurrentPhase());

        match.setPenaltyScores(5, 4);
        match.finalizeMatch();

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("TEAM_ALPHA", match.getWinnerTeamID());
    }

    // ─── correctScore() tests ─────────────────────────────────────────────────

    @Test
    void testCorrectScoreUpdates() {
        Football_match match = createStartedMatch();
        match.recordGoal("TEAM_ALPHA");
        match.correctScore(0, 2);

        assertEquals(0, match.getGoalsA());
        assertEquals(2, match.getGoalsB());
    }

    @Test
    void testCorrectScoreBlockedOnCompletedMatch() {
        Football_match match = createStartedMatch();
        match.advancePhase();
        match.advancePhase();
        match.finalizeMatch(); // COMPLETED

        assertThrows(IllegalStateException.class, () -> match.correctScore(1, 1));
    }

    // ─── Persistence test ─────────────────────────────────────────────────────

    @Test
    void testSaveAndRetrieveFromMongoDB() {
        Football_match match = createStartedMatch();
        match.recordGoal("TEAM_BETA");
        match.advancePhase();
        match.advancePhase();
        match.finalizeMatch();

        matchRepository.save(match);

        Match retrieved = matchRepository.findById(match.getId()).orElseThrow();
        assertTrue(retrieved instanceof Football_match);

        Football_match footballRetrieved = (Football_match) retrieved;
        assertEquals("COMPLETED", footballRetrieved.getStatus());
        assertEquals("TEAM_BETA", footballRetrieved.getWinnerTeamID());
        assertEquals(0, footballRetrieved.getGoalsA());
        assertEquals(1, footballRetrieved.getGoalsB());
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Football_match createMatch() {
        Football_match match = new Football_match();
        match.setTeamAId("TEAM_ALPHA");
        match.setTeamBId("TEAM_BETA");
        match.setStatus("NOT_STARTED");
        match.setStartTime(LocalDateTime.now());
        return match;
    }

    private Football_match createStartedMatch() {
        Football_match match = createMatch();
        match.startMatch();
        return match;
    }

    private Football_match createMatchInPhase(Football_match.MatchPhase phase, boolean isKnockout) {
        Football_match match = createMatch();
        match.setKnockout(isKnockout);
        match.setCurrentPhase(phase);
        match.setStatus("IN_PROGRESS");
        return match;
    }
}