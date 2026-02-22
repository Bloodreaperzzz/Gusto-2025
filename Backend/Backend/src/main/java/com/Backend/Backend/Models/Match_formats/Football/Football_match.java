package com.Backend.Backend.Models.Match_formats.Football;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Football_match extends Match {

    public enum MatchPhase {
        PRE_MATCH,
        FIRST_HALF,
        HALF_TIME,
        SECOND_HALF,
        EXTRA_TIME,
        PENALTY,
        FULL_TIME
    }

    private int goalsA = 0;
    private int goalsB = 0;
    private MatchPhase currentPhase = MatchPhase.PRE_MATCH;
    private Integer penaltyA = null;
    private Integer penaltyB = null;
    private boolean isKnockout = false;

    // Start match - moves from PRE_MATCH to FIRST_HALF
    public void startMatch() {
        if (this.currentPhase != MatchPhase.PRE_MATCH) {
            throw new IllegalStateException("Match has already started.");
        }
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.NOT_STARTED) {
            throw new IllegalStateException("Match is not in scheduled state.");
        }
        this.currentPhase = MatchPhase.FIRST_HALF;
        // Updated: String to Enum set
        this.setStatus(MatchStatus.IN_PROGRESS);
    }

    // Advance phase manually (FIRST_HALF -> HALF_TIME -> SECOND_HALF)
    public void advancePhase() {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        switch (this.currentPhase) {
            case FIRST_HALF -> this.currentPhase = MatchPhase.HALF_TIME;
            case HALF_TIME -> this.currentPhase = MatchPhase.SECOND_HALF;
            case SECOND_HALF -> throw new IllegalStateException("Use finalizeMatch() after second half.");
            case EXTRA_TIME -> throw new IllegalStateException("Use finalizeMatch() after extra time.");
            default -> throw new IllegalStateException("Cannot advance phase from: " + this.currentPhase);
        }
    }

    // Record a goal with phase validation
    public void recordGoal(String teamId) {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        // Goals can only be scored during active play phases
        if (this.currentPhase == MatchPhase.HALF_TIME
                || this.currentPhase == MatchPhase.PRE_MATCH
                || this.currentPhase == MatchPhase.FULL_TIME
                || this.currentPhase == MatchPhase.PENALTY) {
            throw new IllegalStateException("Cannot record goal during phase: " + this.currentPhase);
        }

        if (teamId.equals(this.getTeamAId())) {
            this.goalsA++;
        } else if (teamId.equals(this.getTeamBId())) {
            this.goalsB++;
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    // Correction method for admin misclicks
    public void correctScore(int goalsA, int goalsB) {
        // Updated: String to Enum check
        if (this.getStatus() == MatchStatus.COMPLETED) {
            throw new IllegalStateException("Cannot correct score of a completed match.");
        }
        if (goalsA < 0 || goalsB < 0) {
            throw new IllegalArgumentException("Goals cannot be negative.");
        }
        this.goalsA = goalsA;
        this.goalsB = goalsB;
    }

    // Update penalty scores during shootout
    public void setPenaltyScores(int penaltyA, int penaltyB) {
        if (this.currentPhase != MatchPhase.PENALTY) {
            throw new IllegalStateException("Match is not in penalty phase.");
        }
        if (penaltyA < 0 || penaltyB < 0) {
            throw new IllegalArgumentException("Penalty scores cannot be negative.");
        }
        if (penaltyA == penaltyB) {
            throw new IllegalArgumentException("Penalty shootout cannot end in a draw.");
        }
        this.penaltyA = penaltyA;
        this.penaltyB = penaltyB;
    }

    // State machine for match finalization
    public void finalizeMatch() {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (this.currentPhase != MatchPhase.SECOND_HALF
                && this.currentPhase != MatchPhase.EXTRA_TIME
                && this.currentPhase != MatchPhase.PENALTY) {
            throw new IllegalStateException("Cannot finalize match during phase: " + this.currentPhase);
        }

        // 1. Tie after second half in knockout -> go to extra time
        if (goalsA == goalsB && isKnockout && currentPhase == MatchPhase.SECOND_HALF) {
            this.currentPhase = MatchPhase.EXTRA_TIME;
            return;
        }

        // 2. Still tied after extra time -> go to penalties
        if (goalsA == goalsB && isKnockout && currentPhase == MatchPhase.EXTRA_TIME) {
            this.currentPhase = MatchPhase.PENALTY;
            return;
        }

        // 3. Penalties must be set before finalizing in penalty phase
        if (currentPhase == MatchPhase.PENALTY && (penaltyA == null || penaltyB == null)) {
            throw new IllegalStateException("Penalty scores must be set before finalizing.");
        }

        // 4. Finalize
        // Updated: String to Enum set
        this.setStatus(MatchStatus.COMPLETED);
        this.currentPhase = MatchPhase.FULL_TIME;
        determineWinner();
    }

    private void determineWinner() {
        if (penaltyA != null && penaltyB != null) {
            // Winner decided by penalties
            this.setWinnerTeamID(penaltyA > penaltyB ? this.getTeamAId() : this.getTeamBId());
            return;
        }
        if (goalsA > goalsB) {
            this.setWinnerTeamID(this.getTeamAId());
        } else if (goalsB > goalsA) {
            this.setWinnerTeamID(this.getTeamBId());
        }
        // winnerTeamID stays null for a league draw
    }
}