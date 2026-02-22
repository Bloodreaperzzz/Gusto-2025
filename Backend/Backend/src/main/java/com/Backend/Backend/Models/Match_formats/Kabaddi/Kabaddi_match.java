package com.Backend.Backend.Models.Match_formats.Kabaddi;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Kabaddi_match extends Match {

    public enum KabaddiPhase {
        PRE_MATCH, FIRST_HALF, HALF_TIME, SECOND_HALF, TIEBREAKER, FINISHED
    }

    private int pointsA = 0;
    private int pointsB = 0;

    // Tiebreaker raid scores (5 raids each)
    private int tiebreakerPointsA = 0;
    private int tiebreakerPointsB = 0;
    private int tiebreakerRaidsA = 0; // tracks how many raids Team A has done
    private int tiebreakerRaidsB = 0; // tracks how many raids Team B has done

    private KabaddiPhase phase = KabaddiPhase.PRE_MATCH;
    private boolean knockout = false;

    private static final int MAX_TIEBREAKER_RAIDS = 5;

    public void startMatch() {
        if (this.phase != KabaddiPhase.PRE_MATCH) {
            throw new IllegalStateException("Match has already started.");
        }
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.NOT_STARTED) {
            throw new IllegalStateException("Match is not in scheduled state.");
        }
        this.phase = KabaddiPhase.FIRST_HALF;
        // Updated: String to Enum set
        this.setStatus(MatchStatus.IN_PROGRESS);
    }

    public void advancePhase() {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        switch (this.phase) {
            case FIRST_HALF -> this.phase = KabaddiPhase.HALF_TIME;
            case HALF_TIME -> this.phase = KabaddiPhase.SECOND_HALF;
            case SECOND_HALF -> throw new IllegalStateException("Use finalizeMatch() after second half.");
            case TIEBREAKER -> throw new IllegalStateException("Use recordTiebreakerRaid() during tiebreaker.");
            default -> throw new IllegalStateException("Cannot advance phase from: " + this.phase);
        }
    }

    public void addPoints(String teamId, int points) {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        validatePointEntry(points);

        if (teamId.equals(this.getTeamAId())) {
            this.pointsA += points;
        } else if (teamId.equals(this.getTeamBId())) {
            this.pointsB += points;
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    // Record a single tiebreaker raid result for a team
    public void recordTiebreakerRaid(String teamId, int pointsScored) {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (this.phase != KabaddiPhase.TIEBREAKER) {
            throw new IllegalStateException("Match is not in tiebreaker phase.");
        }
        if (pointsScored < 0 || pointsScored > 10) {
            throw new IllegalArgumentException("Invalid raid points. Must be between 0 and 10.");
        }

        if (teamId.equals(this.getTeamAId())) {
            if (tiebreakerRaidsA >= MAX_TIEBREAKER_RAIDS) {
                throw new IllegalStateException("Team A has already completed all 5 tiebreaker raids.");
            }
            this.tiebreakerPointsA += pointsScored;
            this.tiebreakerRaidsA++;
        } else if (teamId.equals(this.getTeamBId())) {
            if (tiebreakerRaidsB >= MAX_TIEBREAKER_RAIDS) {
                throw new IllegalStateException("Team B has already completed all 5 tiebreaker raids.");
            }
            this.tiebreakerPointsB += pointsScored;
            this.tiebreakerRaidsB++;
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }

        // Auto finalize once both teams complete all 5 raids
        if (tiebreakerRaidsA == MAX_TIEBREAKER_RAIDS && tiebreakerRaidsB == MAX_TIEBREAKER_RAIDS) {
            finalizeTiebreaker();
        }
    }

    private void finalizeTiebreaker() {
        if (tiebreakerPointsA == tiebreakerPointsB) {
            // Reset and replay tiebreaker raids
            this.tiebreakerPointsA = 0;
            this.tiebreakerPointsB = 0;
            this.tiebreakerRaidsA = 0;
            this.tiebreakerRaidsB = 0;
            return; // stays in TIEBREAKER phase for another round
        }

        // Updated: String to Enum set
        this.setStatus(MatchStatus.COMPLETED);
        this.phase = KabaddiPhase.FINISHED;
        this.setWinnerTeamID(
                tiebreakerPointsA > tiebreakerPointsB
                        ? this.getTeamAId()
                        : this.getTeamBId()
        );
    }

    public void correctScore(String teamId, int newTotalPoints) {
        // Updated: String to Enum check
        if (this.getStatus() == MatchStatus.COMPLETED) {
            throw new IllegalStateException("Cannot correct score of a completed match.");
        }
        if (newTotalPoints < 0) {
            throw new IllegalArgumentException("Score cannot be negative.");
        }
        if (!teamId.equals(this.getTeamAId()) && !teamId.equals(this.getTeamBId())) {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
        if (this.phase == KabaddiPhase.TIEBREAKER) {
            throw new IllegalStateException("Use correctTiebreakerScore() during tiebreaker.");
        }

        if (teamId.equals(this.getTeamAId())) this.pointsA = newTotalPoints;
        else this.pointsB = newTotalPoints;
    }

    public void correctTiebreakerScore(String teamId, int newPoints, int newRaidCount) {
        // Updated: String to Enum check
        if (this.getStatus() == MatchStatus.COMPLETED) {
            throw new IllegalStateException("Cannot correct score of a completed match.");
        }
        if (this.phase != KabaddiPhase.TIEBREAKER) {
            throw new IllegalStateException("Match is not in tiebreaker phase.");
        }
        if (newPoints < 0) {
            throw new IllegalArgumentException("Score cannot be negative.");
        }
        if (newRaidCount < 0 || newRaidCount > MAX_TIEBREAKER_RAIDS) {
            throw new IllegalArgumentException("Raid count must be between 0 and 5.");
        }
        if (!teamId.equals(this.getTeamAId()) && !teamId.equals(this.getTeamBId())) {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }

        if (teamId.equals(this.getTeamAId())) {
            this.tiebreakerPointsA = newPoints;
            this.tiebreakerRaidsA = newRaidCount;
        } else {
            this.tiebreakerPointsB = newPoints;
            this.tiebreakerRaidsB = newRaidCount;
        }
    }

    public void finalizeMatch() {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (this.phase != KabaddiPhase.SECOND_HALF) {
            throw new IllegalStateException("Cannot finalize match during phase: " + this.phase);
        }

        // Tie in knockout -> go to tiebreaker raids
        if (pointsA == pointsB && knockout) {
            this.phase = KabaddiPhase.TIEBREAKER;
            return;
        }

        // Updated: String to Enum set
        this.setStatus(MatchStatus.COMPLETED);
        this.phase = KabaddiPhase.FINISHED;

        if (pointsA > pointsB) {
            this.setWinnerTeamID(this.getTeamAId());
        } else if (pointsB > pointsA) {
            this.setWinnerTeamID(this.getTeamBId());
        }
    }

    private void validatePointEntry(int points) {
        if (this.phase == KabaddiPhase.PRE_MATCH
                || this.phase == KabaddiPhase.FINISHED
                || this.phase == KabaddiPhase.HALF_TIME
                || this.phase == KabaddiPhase.TIEBREAKER) {
            throw new IllegalStateException("Cannot add points during phase: " + this.phase);
        }
        if (points <= 0 || points > 10) {
            throw new IllegalArgumentException("Invalid Kabaddi points. Must be between 1 and 10.");
        }
    }
}