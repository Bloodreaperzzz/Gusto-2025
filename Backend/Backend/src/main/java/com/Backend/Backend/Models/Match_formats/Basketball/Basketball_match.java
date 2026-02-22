package com.Backend.Backend.Models.Match_formats.Basketball;

import com.Backend.Backend.Models.Match;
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
        if (!"NOT_STARTED".equals(this.getStatus())) {
            throw new IllegalStateException("Match cannot be started. Current status: " + this.getStatus());
        }
        this.currentQuarter = 1;
        this.setStatus("IN_PROGRESS");
    }

    public void addPoints(String teamId, int points) {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress. Current status: " + this.getStatus());
        }
        if (points != 1 && points != 2 && points != 3) {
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
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (currentQuarter >= 4 && !isOvertime) {
            throw new IllegalStateException("Regular quarters over. Call finalizeMatch() to check for overtime.");
        }
        currentQuarter++;
    }

    public void finalizeMatch() {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (isOvertime && scoreA == scoreB) {
            this.currentQuarter++;
            return;
        }
        if (scoreA == scoreB) {
            this.isOvertime = true;
            this.currentQuarter++;
            return;
        }
        this.setStatus("COMPLETED");
        this.setWinnerTeamID(scoreA > scoreB ? this.getTeamAId() : this.getTeamBId());
    }

    public void correctScore(int newScoreA, int newScoreB) {
        if ("COMPLETED".equals(this.getStatus())) {
            throw new IllegalStateException("Cannot correct score of a completed match.");
        }
        if (newScoreA < 0 || newScoreB < 0) {
            throw new IllegalArgumentException("Scores cannot be negative.");
        }
        this.scoreA = newScoreA;
        this.scoreB = newScoreB;
    }
}