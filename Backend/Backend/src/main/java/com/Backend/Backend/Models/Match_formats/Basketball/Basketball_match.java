package com.Backend.Backend.Models.Match_formats.Basketball;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Basketball_match extends Match {

    private int scoreA = 0;
    private int scoreB = 0;
    private int currentQuarter = 0;
    private boolean isOvertime = false;

    public void startMatch() {
        // Updated to use Enum
        if (this.getStatus() != MatchStatus.NOT_STARTED) {
            throw new IllegalStateException("Match cannot be started. Current status: " + this.getStatus());
        }
        this.currentQuarter = 1;
        this.setStatus(MatchStatus.IN_PROGRESS);
    }

    public void addPoints(String teamId, int points) {
        // Updated to use Enum
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        // Basketball only allows 1 (free throw), 2 (field goal), or 3 points
        if (points < 1 || points > 3) {
            throw new IllegalArgumentException("Invalid basketball points. Must be 1, 2, or 3.");
        }

        if (teamId.equals(this.getTeamAId())) {
            scoreA += points;
        } else if (teamId.equals(this.getTeamBId())) {
            scoreB += points;
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    public void nextQuarter() {
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }
        // Prevent moving past 4th quarter without checking for OT
        if (currentQuarter >= 4 && !isOvertime) {
            throw new IllegalStateException("Regular quarters over. Call finalizeMatch() to check for overtime.");
        }
        currentQuarter++;
    }

    public void finalizeMatch() {
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }

        // Handle Tie: If scores are equal, move to Overtime
        if (scoreA == scoreB) {
            this.isOvertime = true;
            this.currentQuarter++; // Increments to 5 (OT1), 6 (OT2), etc.
            return;
        }

        // If not a tie, finish the match
        this.setStatus(MatchStatus.COMPLETED);
        this.setWinnerTeamID(scoreA > scoreB ? this.getTeamAId() : this.getTeamBId());
    }

    public void correctScore(int newScoreA, int newScoreB) {
        if (this.getStatus() == MatchStatus.COMPLETED) {
            throw new IllegalStateException("Cannot correct score of a completed match.");
        }
        if (newScoreA < 0 || newScoreB < 0) {
            throw new IllegalArgumentException("Scores cannot be negative.");
        }
        this.scoreA = newScoreA;
        this.scoreB = newScoreB;
    }
}