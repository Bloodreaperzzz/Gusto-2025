package com.Backend.Backend.RepositoryTest;

import com.Backend.Backend.Models.Match_formats.Kabaddi.Kabaddi_match;
import com.Backend.Backend.Repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
public class Kabaddi_match_test {

    @Autowired
    private MatchRepository matchRepository;

    @BeforeEach
    void clean() {
        matchRepository.deleteAll();
    }

    // ─── startMatch() tests ───────────────────────────────────────────────────

    @Test
    void testCannotAddPointsInPreMatch() {
        Kabaddi_match match = createMatch(false);
        assertThrows(IllegalStateException.class,
                () -> match.addPoints("RAIDERS", 2));
    }

    @Test
    void testStartMatchSetsCorrectPhaseAndStatus() {
        Kabaddi_match match = createMatch(false);
        match.startMatch();

        assertEquals(Kabaddi_match.KabaddiPhase.FIRST_HALF, match.getPhase());
        assertEquals("IN_PROGRESS", match.getStatus());
    }

    @Test
    void testCannotStartMatchTwice() {
        Kabaddi_match match = createMatch(false);
        match.startMatch();
        assertThrows(IllegalStateException.class, match::startMatch);
    }

    // ─── addPoints() tests ────────────────────────────────────────────────────

    @Test
    void testAddPointsTeamA() {
        Kabaddi_match match = createStartedMatch(false);
        match.addPoints("RAIDERS", 3);
        assertEquals(3, match.getPointsA());
    }

    @Test
    void testAddPointsTeamB() {
        Kabaddi_match match = createStartedMatch(false);
        match.addPoints("DEFENDERS", 4);
        assertEquals(4, match.getPointsB());
    }

    @Test
    void testInvalidTeamIdThrows() {
        Kabaddi_match match = createStartedMatch(false);
        assertThrows(IllegalArgumentException.class,
                () -> match.addPoints("INVALID_TEAM", 2));
    }

    @Test
    void testInvalidPointsThrows() {
        Kabaddi_match match = createStartedMatch(false);
        assertThrows(IllegalArgumentException.class,
                () -> match.addPoints("RAIDERS", 0));
        assertThrows(IllegalArgumentException.class,
                () -> match.addPoints("RAIDERS", 11));
    }

    @Test
    void testCannotAddPointsDuringHalfTime() {
        Kabaddi_match match = createStartedMatch(false);
        match.advancePhase(); // FIRST_HALF -> HALF_TIME
        assertThrows(IllegalStateException.class,
                () -> match.addPoints("RAIDERS", 2));
    }

    @Test
    void testCannotAddPointsDuringTiebreaker() {
        Kabaddi_match match = createStartedMatch(true);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5); // tie
        match.finalizeMatch(); // goes to TIEBREAKER
        assertThrows(IllegalStateException.class,
                () -> match.addPoints("RAIDERS", 2));
    }

    // ─── advancePhase() tests ─────────────────────────────────────────────────

    @Test
    void testAdvancePhaseFirstHalfToHalfTime() {
        Kabaddi_match match = createStartedMatch(false);
        match.advancePhase();
        assertEquals(Kabaddi_match.KabaddiPhase.HALF_TIME, match.getPhase());
    }

    @Test
    void testAdvancePhaseHalfTimeToSecondHalf() {
        Kabaddi_match match = createStartedMatch(false);
        match.advancePhase(); // -> HALF_TIME
        match.advancePhase(); // -> SECOND_HALF
        assertEquals(Kabaddi_match.KabaddiPhase.SECOND_HALF, match.getPhase());
    }

    @Test
    void testAdvancePhaseFromSecondHalfThrows() {
        Kabaddi_match match = createStartedMatch(false);
        advanceToSecondHalf(match);
        assertThrows(IllegalStateException.class, match::advancePhase);
    }

    // ─── finalizeMatch() tests ────────────────────────────────────────────────

    @Test
    void testFinalizeMatchTeamAWins() {
        Kabaddi_match match = createStartedMatch(false);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 10);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch();

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("RAIDERS", match.getWinnerTeamID());
    }

    @Test
    void testFinalizeMatchTeamBWins() {
        Kabaddi_match match = createStartedMatch(false);
        advanceToSecondHalf(match);
        match.addPoints("DEFENDERS", 10);
        match.addPoints("RAIDERS", 5);
        match.finalizeMatch();

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("DEFENDERS", match.getWinnerTeamID());
    }

    @Test
    void testFinalizeLeagueDrawNoWinner() {
        Kabaddi_match match = createStartedMatch(false);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch();

        assertEquals("COMPLETED", match.getStatus());
        assertNull(match.getWinnerTeamID()); // draw in league
    }

    @Test
    void testCannotFinalizeBeforeSecondHalf() {
        Kabaddi_match match = createStartedMatch(false);
        assertThrows(IllegalStateException.class, match::finalizeMatch);
    }

    // ─── tiebreaker raids tests ───────────────────────────────────────────────

    @Test
    void testKnockoutTieGoesToTiebreaker() {
        Kabaddi_match match = createStartedMatch(true);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch();

        assertEquals(Kabaddi_match.KabaddiPhase.TIEBREAKER, match.getPhase());
        assertNull(match.getWinnerTeamID());
    }

    @Test
    void testTiebreakerRaidsTeamAWins() {
        Kabaddi_match match = createStartedMatch(true);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch(); // -> TIEBREAKER

        recordRaids(match, "RAIDERS", 5, 3);
        recordRaids(match, "DEFENDERS", 5, 1);

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("RAIDERS", match.getWinnerTeamID());
    }

    @Test
    void testTiebreakerRaidsTeamBWins() {
        Kabaddi_match match = createStartedMatch(true);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch(); // -> TIEBREAKER

        recordRaids(match, "RAIDERS", 5, 1);
        recordRaids(match, "DEFENDERS", 5, 3);

        assertEquals("COMPLETED", match.getStatus());
        assertEquals("DEFENDERS", match.getWinnerTeamID());
    }

    @Test
    void testTiebreakerResetsOnTie() {
        Kabaddi_match match = createStartedMatch(true);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch(); // -> TIEBREAKER

        recordRaids(match, "RAIDERS", 5, 2);
        recordRaids(match, "DEFENDERS", 5, 2);

        assertEquals(Kabaddi_match.KabaddiPhase.TIEBREAKER, match.getPhase());
        assertEquals(0, match.getTiebreakerRaidsA());
        assertEquals(0, match.getTiebreakerRaidsB());
    }

    @Test
    void testCannotExceedFiveTiebreakerRaids() {
        Kabaddi_match match = createStartedMatch(true);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch();

        recordRaids(match, "RAIDERS", 5, 2);
        assertThrows(IllegalStateException.class,
                () -> match.recordTiebreakerRaid("RAIDERS", 2));
    }

    @Test
    void testCannotRecordTiebreakerRaidOutsideTiebreakerPhase() {
        Kabaddi_match match = createStartedMatch(false);
        advanceToSecondHalf(match);
        assertThrows(IllegalStateException.class,
                () -> match.recordTiebreakerRaid("RAIDERS", 2));
    }

    // ─── correctScore() tests ─────────────────────────────────────────────────

    @Test
    void testCorrectScoreUpdatesPoints() {
        Kabaddi_match match = createStartedMatch(false);
        match.addPoints("RAIDERS", 3);
        match.correctScore("RAIDERS", 7);
        assertEquals(7, match.getPointsA());
    }

    @Test
    void testCorrectScoreBlockedOnCompletedMatch() {
        Kabaddi_match match = createStartedMatch(false);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.finalizeMatch();
        assertThrows(IllegalStateException.class,
                () -> match.correctScore("RAIDERS", 3));
    }

    @Test
    void testCorrectScoreNegativeThrows() {
        Kabaddi_match match = createStartedMatch(false);
        assertThrows(IllegalArgumentException.class,
                () -> match.correctScore("RAIDERS", -1));
    }

    @Test
    void testCorrectTiebreakerScore() {
        Kabaddi_match match = createStartedMatch(true);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 5);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch();

        match.recordTiebreakerRaid("RAIDERS", 2);
        match.correctTiebreakerScore("RAIDERS", 5, 1);

        assertEquals(5, match.getTiebreakerPointsA());
        assertEquals(1, match.getTiebreakerRaidsA());
    }

    // ─── persistence test ─────────────────────────────────────────────────────

    @Test
    void testSaveAndRetrieveFromMongoDB() {
        Kabaddi_match match = createStartedMatch(false);
        advanceToSecondHalf(match);
        match.addPoints("RAIDERS", 8);
        match.addPoints("DEFENDERS", 5);
        match.finalizeMatch();

        matchRepository.save(match);

        Kabaddi_match retrieved = (Kabaddi_match) matchRepository
                .findById(match.getId())
                .orElseThrow();

        assertEquals("COMPLETED", retrieved.getStatus());
        assertEquals("RAIDERS", retrieved.getWinnerTeamID());
        assertEquals(8, retrieved.getPointsA());
        assertEquals(5, retrieved.getPointsB());
        assertEquals(Kabaddi_match.KabaddiPhase.FINISHED, retrieved.getPhase());
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private Kabaddi_match createMatch(boolean knockout) {
        Kabaddi_match match = new Kabaddi_match();
        match.setTeamAId("RAIDERS");
        match.setTeamBId("DEFENDERS");
        match.setKnockout(knockout);
        match.setStatus("NOT_STARTED");
        return match;
    }

    private Kabaddi_match createStartedMatch(boolean knockout) {
        Kabaddi_match match = createMatch(knockout);
        match.startMatch();
        return match;
    }

    private void advanceToSecondHalf(Kabaddi_match match) {
        match.advancePhase(); // FIRST_HALF -> HALF_TIME
        match.advancePhase(); // HALF_TIME -> SECOND_HALF
    }

    private void recordRaids(Kabaddi_match match, String teamId, int count, int pointsPerRaid) {
        for (int i = 0; i < count; i++) {
            match.recordTiebreakerRaid(teamId, pointsPerRaid);
        }
    }
}