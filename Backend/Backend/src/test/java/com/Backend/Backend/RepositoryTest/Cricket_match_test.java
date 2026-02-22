package com.Backend.Backend.RepositoryTest;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Match_formats.Cricket.Cricket_match;
import com.Backend.Backend.Repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
public class Cricket_match_test {

    @Autowired
    private MatchRepository matchRepository;

    @BeforeEach
    void clean() {
        matchRepository.deleteAll();
    }

    // ─── startMatch() tests ───────────────────────────────────────────────────

    @Test
    void testStartMatchSetsCorrectPhaseAndStatus() {
        Cricket_match match = createMatch();
        match.startMatch();

        assertEquals(Cricket_match.CricketPhase.FIRST_INNINGS, match.getPhase());
        assertEquals("IN_PROGRESS", match.getStatus());
    }

    @Test
    void testCannotStartMatchWithoutOvers() {
        Cricket_match match = new Cricket_match();
        match.setTeamAId("TEAM_ALPHA");
        match.setTeamBId("TEAM_BETA");
        match.setStatus("NOT_STARTED");
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    @Test
    void testCannotStartMatchTwice() {
        Cricket_match match = createMatch();
        match.startMatch();
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    @Test
    void testCannotStartMatchWithWrongStatus() {
        Cricket_match match = createMatch();
        match.setStatus("IN_PROGRESS");
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    // ─── addRuns() tests ──────────────────────────────────────────────────────

    @Test
    void testAddRunsTeamA() {
        Cricket_match match = createStartedMatch();
        match.addRuns("TEAM_ALPHA", 6);
        assertEquals(6, match.getRunsA());
    }

    @Test
    void testAddRunsTeamBInSecondInnings() {
        Cricket_match match = createMatchInSecondInnings();
        match.addRuns("TEAM_BETA", 4);
        assertEquals(4, match.getRunsB());
    }

    @Test
    void testCannotAddNegativeRuns() {
        Cricket_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class,
                () -> match.addRuns("TEAM_ALPHA", -1));
    }

    @Test
    void testTeamACannotBatInSecondInnings() {
        Cricket_match match = createMatchInSecondInnings();
        assertThrows(IllegalStateException.class,
                () -> match.addRuns("TEAM_ALPHA", 4));
    }

    @Test
    void testTeamBCannotBatInFirstInnings() {
        Cricket_match match = createStartedMatch();
        assertThrows(IllegalStateException.class,
                () -> match.addRuns("TEAM_BETA", 4));
    }

    @Test
    void testInvalidTeamIdThrows() {
        Cricket_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class,
                () -> match.addRuns("INVALID_TEAM", 4));
    }

    @Test
    void testCannotAddRunsDuringInningsBreak() {
        Cricket_match match = createStartedMatch();
        match.switchInnings();
        assertThrows(IllegalStateException.class,
                () -> match.addRuns("TEAM_ALPHA", 4));
    }

    // ─── addBall() tests ──────────────────────────────────────────────────────

    @Test
    void testAddBallIncrementsCount() {
        Cricket_match match = createStartedMatch();
        match.addBall("TEAM_ALPHA");
        assertEquals(1, match.getBallsA());
    }

    @Test
    void testAddBallAutoEndsInningsOnOversComplete() {
        Cricket_match match = createStartedMatch(); // 2 overs = 12 balls
        for (int i = 0; i < 12; i++) {
            match.addBall("TEAM_ALPHA");
        }
        assertEquals(Cricket_match.CricketPhase.INNINGS_BREAK, match.getPhase());
    }

    @Test
    void testAddBallAutoEndsInningsOnAllOut() {
        Cricket_match match = createStartedMatch();
        for (int i = 0; i < 10; i++) {
            match.addWicket("TEAM_ALPHA");
        }
        match.addBall("TEAM_ALPHA");
        assertEquals(Cricket_match.CricketPhase.INNINGS_BREAK, match.getPhase());
    }

    // ─── addWicket() tests ────────────────────────────────────────────────────

    @Test
    void testAddWicketIncrementsCount() {
        Cricket_match match = createStartedMatch();
        match.addWicket("TEAM_ALPHA");
        assertEquals(1, match.getWicketsA());
    }

    @Test
    void testCannotExceedMaxWickets() {
        Cricket_match match = createStartedMatch();
        for (int i = 0; i < 10; i++) {
            match.addWicket("TEAM_ALPHA");
        }
        assertThrows(IllegalStateException.class,
                () -> match.addWicket("TEAM_ALPHA"));
    }

    // ─── innings transition tests ─────────────────────────────────────────────

    @Test
    void testSwitchInningsMoveToBreak() {
        Cricket_match match = createStartedMatch();
        match.switchInnings();
        assertEquals(Cricket_match.CricketPhase.INNINGS_BREAK, match.getPhase());
    }

    @Test
    void testCannotSwitchInningsDuringSecondInnings() {
        Cricket_match match = createMatchInSecondInnings();
        assertThrows(IllegalStateException.class, match::switchInnings);
    }

    @Test
    void testStartSecondInnings() {
        Cricket_match match = createStartedMatch();
        match.switchInnings();
        match.startSecondInnings();
        assertEquals(Cricket_match.CricketPhase.SECOND_INNINGS, match.getPhase());
    }

    @Test
    void testCannotStartSecondInningsWithoutBreak() {
        Cricket_match match = createStartedMatch();
        assertThrows(IllegalStateException.class, match::startSecondInnings);
    }

    // ─── finalizeMatch() tests ────────────────────────────────────────────────

    @Test
    void testFinalizeMatchTeamAWins() {
        // 1. Start in First Innings
        Cricket_match match = createStartedMatch();

        // 2. Team A scores while it's their turn
        match.addRuns("TEAM_ALPHA", 100);

        // 3. Transition to Second Innings
        match.switchInnings();
        match.startSecondInnings();

        // 4. Team B scores less
        match.addRuns("TEAM_BETA", 50);

        // 5. Finalize
        match.finalizeMatch();

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("TEAM_ALPHA", match.getWinnerTeamID());
    }

    @Test
    void testFinalizeMatchTeamBWins() {
        Cricket_match match = createMatchInSecondInnings();
        match.addRuns("TEAM_BETA", 100);
        match.finalizeMatch();

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("TEAM_BETA", match.getWinnerTeamID());
    }

    @Test
    void testFinalizeLeagueDrawNoWinner() {
        Cricket_match match = createMatchInSecondInnings();
        // both teams score 0, tied draw in league
        match.finalizeMatch();

        assertEquals("COMPLETED", match.getStatus());
        assertNull(match.getWinnerTeamID());
    }

    @Test
    void testCannotFinalizeInFirstInnings() {
        Cricket_match match = createStartedMatch();
        assertThrows(IllegalStateException.class, match::finalizeMatch);
    }

    @Test
    void testKnockoutTieGoesToSuperOver() {
        Cricket_match match = createMatchInSecondInnings();
        match.setKnockout(true);
        // both 0 runs, tied
        match.finalizeMatch();

        assertEquals(Cricket_match.CricketPhase.SUPER_OVER, match.getPhase());
        assertNull(match.getWinnerTeamID());
    }

    // ─── super over tests ─────────────────────────────────────────────────────

    @Test
    void testSuperOverTeamAWins() {
        Cricket_match match = createMatchInSecondInnings();
        match.setKnockout(true);
        match.finalizeMatch(); // -> SUPER_OVER

        // Team A bats 6 balls and scores more
        for (int i = 0; i < 6; i++) {
            match.addRuns("TEAM_ALPHA", 2);
            match.addBall("TEAM_ALPHA");
        }
        for (int i = 0; i < 6; i++) {
            match.addBall("TEAM_BETA");
        }

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("TEAM_ALPHA", match.getWinnerTeamID());
    }

    @Test
    void testCannotExceedSuperOverBalls() {
        Cricket_match match = createMatchInSecondInnings();
        match.setKnockout(true);
        match.finalizeMatch(); // -> SUPER_OVER

        for (int i = 0; i < 6; i++) {
            match.addBall("TEAM_ALPHA");
        }
        assertThrows(IllegalStateException.class,
                () -> match.addBall("TEAM_ALPHA"));
    }

    // ─── correctScore() tests ─────────────────────────────────────────────────

    @Test
    void testCorrectScoreUpdates() {
        Cricket_match match = createStartedMatch();
        match.addRuns("TEAM_ALPHA", 3);
        match.correctScore("TEAM_ALPHA", 10, 2, 8);

        assertEquals(10, match.getRunsA());
        assertEquals(2, match.getWicketsA());
        assertEquals(8, match.getBallsA());
    }

    @Test
    void testCorrectScoreBlockedOnCompletedMatch() {
        Cricket_match match = createMatchInSecondInnings();
        match.finalizeMatch();
        assertThrows(IllegalStateException.class,
                () -> match.correctScore("TEAM_ALPHA", 10, 2, 8));
    }

    @Test
    void testCorrectScoreNegativeThrows() {
        Cricket_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class,
                () -> match.correctScore("TEAM_ALPHA", -1, 0, 0));
    }

    @Test
    void testCorrectScoreExceedMaxWicketsThrows() {
        Cricket_match match = createStartedMatch();
        assertThrows(IllegalArgumentException.class,
                () -> match.correctScore("TEAM_ALPHA", 50, 11, 30));
    }

    // ─── getDisplayOvers() tests ──────────────────────────────────────────────

    @Test
    void testDisplayOversExactOver() {
        Cricket_match match = createMatch();
        assertEquals("1.0", match.getDisplayOvers(6));
        assertEquals("2.0", match.getDisplayOvers(12));
    }

    @Test
    void testDisplayOversPartialOver() {
        Cricket_match match = createMatch();
        assertEquals("0.5", match.getDisplayOvers(5));
        assertEquals("1.2", match.getDisplayOvers(8));
        assertEquals("1.5", match.getDisplayOvers(11));
    }

    // ─── persistence test ─────────────────────────────────────────────────────

    @Test
    void testSaveAndRetrieveFromMongoDB() {
        Cricket_match match = createStartedMatch();
        match.addRuns("TEAM_ALPHA", 6);
        match.addBall("TEAM_ALPHA");
        match.addRuns("TEAM_ALPHA", 1);
        match.addBall("TEAM_ALPHA");
        match.switchInnings();
        match.startSecondInnings();
        match.finalizeMatch();

        matchRepository.save(match);

        Match retrieved = matchRepository.findById(match.getId()).orElseThrow();
        assertNotNull(retrieved);
        assertTrue(retrieved instanceof Cricket_match);

        Cricket_match cricketRetrieved = (Cricket_match) retrieved;
        assertEquals("COMPLETED", cricketRetrieved.getStatus());
        assertEquals("TEAM_ALPHA", cricketRetrieved.getWinnerTeamID());
        assertEquals(7, cricketRetrieved.getRunsA());
        assertEquals(2, cricketRetrieved.getBallsA());
        assertEquals(Cricket_match.CricketPhase.FINISHED, cricketRetrieved.getPhase());
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private Cricket_match createMatch() {
        Cricket_match match = new Cricket_match();
        match.setTeamAId("TEAM_ALPHA");
        match.setTeamBId("TEAM_BETA");
        match.setTotalOvers(2); // keep small for tests
        match.setStatus("NOT_STARTED");
        match.setStartTime(LocalDateTime.now());
        return match;
    }

    private Cricket_match createStartedMatch() {
        Cricket_match match = createMatch();
        match.startMatch();
        return match;
    }

    private Cricket_match createMatchInSecondInnings() {
        Cricket_match match = createStartedMatch();
        match.switchInnings();
        match.startSecondInnings();
        return match;
    }
}