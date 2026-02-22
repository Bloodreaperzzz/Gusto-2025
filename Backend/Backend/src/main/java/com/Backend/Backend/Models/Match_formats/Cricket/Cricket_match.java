package com.Backend.Backend.Models.Match_formats.Cricket;

import com.Backend.Backend.Models.Match;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Cricket_match extends Match {

    public enum CricketPhase {
        PRE_MATCH, FIRST_INNINGS, INNINGS_BREAK, SECOND_INNINGS, SUPER_OVER, FINISHED
    }

    private static final int MAX_WICKETS = 10;

    private int runsA = 0;
    private int wicketsA = 0;
    private int ballsA = 0;

    private int runsB = 0;
    private int wicketsB = 0;
    private int ballsB = 0;

    // Super over tracking
    private int superOverRunsA = 0;
    private int superOverRunsB = 0;
    private int superOverWicketsA = 0;
    private int superOverWicketsB = 0;
    private int superOverBallsA = 0;
    private int superOverBallsB = 0;

    private int totalOvers;
    private boolean knockout = false;
    private CricketPhase phase = CricketPhase.PRE_MATCH;

    private static final int SUPER_OVER_BALLS = 6; // 1 over

    public void startMatch() {
        if (this.phase != CricketPhase.PRE_MATCH) {
            throw new IllegalStateException("Match has already started.");
        }
        if (!"NOT_STARTED".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in scheduled state.");
        }
        if (this.totalOvers <= 0) {
            throw new IllegalStateException("Total overs must be set before starting.");
        }
        this.phase = CricketPhase.FIRST_INNINGS;
        this.setStatus("IN_PROGRESS");
    }

    public void switchInnings() {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (this.phase != CricketPhase.FIRST_INNINGS) {
            throw new IllegalStateException("Can only switch innings after first innings.");
        }
        this.phase = CricketPhase.INNINGS_BREAK;
    }

    public void startSecondInnings() {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (this.phase != CricketPhase.INNINGS_BREAK) {
            throw new IllegalStateException("Must be in innings break to start second innings.");
        }
        this.phase = CricketPhase.SECOND_INNINGS;
    }

    public void addRuns(String teamId, int runs) {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (runs < 0) {
            throw new IllegalArgumentException("Runs cannot be negative.");
        }
        validateActiveInningsPhase();

        if (phase == CricketPhase.SUPER_OVER) {
            addSuperOverRuns(teamId, runs);
            return;
        }

        if (teamId.equals(this.getTeamAId())) {
            if (this.phase != CricketPhase.FIRST_INNINGS) {
                throw new IllegalStateException("Team A bats in first innings only.");
            }
            this.runsA += runs;
        } else if (teamId.equals(this.getTeamBId())) {
            if (this.phase != CricketPhase.SECOND_INNINGS) {
                throw new IllegalStateException("Team B bats in second innings only.");
            }
            this.runsB += runs;
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    public void addBall(String teamId) {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        validateActiveInningsPhase();

        if (phase == CricketPhase.SUPER_OVER) {
            addSuperOverBall(teamId);
            return;
        }

        if (teamId.equals(this.getTeamAId())) {
            if (this.phase != CricketPhase.FIRST_INNINGS) {
                throw new IllegalStateException("Team A bats in first innings only.");
            }
            this.ballsA++;
            checkInningsComplete(this.ballsA, this.wicketsA, this.runsA, true);
        } else if (teamId.equals(this.getTeamBId())) {
            if (this.phase != CricketPhase.SECOND_INNINGS) {
                throw new IllegalStateException("Team B bats in second innings only.");
            }
            this.ballsB++;
            checkInningsComplete(this.ballsB, this.wicketsB, this.runsB, false);
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    public void addWicket(String teamId) {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        validateActiveInningsPhase();

        if (phase == CricketPhase.SUPER_OVER) {
            addSuperOverWicket(teamId);
            return;
        }

        if (teamId.equals(this.getTeamAId())) {
            if (this.phase != CricketPhase.FIRST_INNINGS) {
                throw new IllegalStateException("Team A bats in first innings only.");
            }
            if (this.wicketsA >= MAX_WICKETS) {
                throw new IllegalStateException("Team A already lost all wickets.");
            }
            this.wicketsA++;
        } else if (teamId.equals(this.getTeamBId())) {
            if (this.phase != CricketPhase.SECOND_INNINGS) {
                throw new IllegalStateException("Team B bats in second innings only.");
            }
            if (this.wicketsB >= MAX_WICKETS) {
                throw new IllegalStateException("Team B already lost all wickets.");
            }
            this.wicketsB++;
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    // Auto-end innings if overs complete or all out
    private void checkInningsComplete(int balls, int wickets, int runs, boolean isFirstInnings) {
        int maxBalls = totalOvers * 6;
        boolean oversComplete = balls >= maxBalls;
        boolean allOut = wickets >= MAX_WICKETS;

        if (isFirstInnings && (oversComplete || allOut)) {
            this.phase = CricketPhase.INNINGS_BREAK;
            return;
        }

        // Second innings: also check if target is chased
        if (!isFirstInnings) {
            boolean targetChased = runs > runsA;
            if (oversComplete || allOut || targetChased) {
                finalizeMatch();
            }
        }
    }

    // Super over methods
    private void addSuperOverRuns(String teamId, int runs) {
        if (teamId.equals(this.getTeamAId())) this.superOverRunsA += runs;
        else if (teamId.equals(this.getTeamBId())) this.superOverRunsB += runs;
        else throw new IllegalArgumentException("Invalid team ID: " + teamId);
    }

    private void addSuperOverBall(String teamId) {
        if (teamId.equals(this.getTeamAId())) {
            if (superOverBallsA >= SUPER_OVER_BALLS) {
                throw new IllegalStateException("Team A super over is complete.");
            }
            this.superOverBallsA++;
        } else if (teamId.equals(this.getTeamBId())) {
            if (superOverBallsB >= SUPER_OVER_BALLS) {
                throw new IllegalStateException("Team B super over is complete.");
            }
            this.superOverBallsB++;
            // Auto finalize when both teams complete super over
            if (superOverBallsA >= SUPER_OVER_BALLS && superOverBallsB >= SUPER_OVER_BALLS) {
                finalizeSuperOver();
            }
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    private void addSuperOverWicket(String teamId) {
        if (teamId.equals(this.getTeamAId())) {
            this.superOverWicketsA++;
        } else if (teamId.equals(this.getTeamBId())) {
            this.superOverWicketsB++;
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }
    }

    private void finalizeSuperOver() {
        this.setStatus("COMPLETED");
        this.phase = CricketPhase.FINISHED;
        if (superOverRunsA > superOverRunsB) {
            this.setWinnerTeamID(this.getTeamAId());
        } else if (superOverRunsB > superOverRunsA) {
            this.setWinnerTeamID(this.getTeamBId());
        }
        // Extremely rare but if still tied, no winner set
    }

    public void correctScore(String teamId, int runs, int wickets, int balls) {
        if ("COMPLETED".equals(this.getStatus())) {
            throw new IllegalStateException("Cannot correct score of a completed match.");
        }
        if (runs < 0 || wickets < 0 || balls < 0) {
            throw new IllegalArgumentException("Values cannot be negative.");
        }
        if (wickets > MAX_WICKETS) {
            throw new IllegalArgumentException("Wickets cannot exceed 10.");
        }
        if (!teamId.equals(this.getTeamAId()) && !teamId.equals(this.getTeamBId())) {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }

        if (teamId.equals(this.getTeamAId())) {
            this.runsA = runs;
            this.wicketsA = wickets;
            this.ballsA = balls;
        } else {
            this.runsB = runs;
            this.wicketsB = wickets;
            this.ballsB = balls;
        }
    }

    public void finalizeMatch() {
        if (!"IN_PROGRESS".equals(this.getStatus())) {
            throw new IllegalStateException("Match is not in progress.");
        }
        if (this.phase != CricketPhase.SECOND_INNINGS) {
            throw new IllegalStateException("Cannot finalize match during phase: " + this.phase);
        }

        // Tie in knockout -> super over
        if (runsA == runsB && knockout) {
            this.phase = CricketPhase.SUPER_OVER;
            return;
        }

        this.setStatus("COMPLETED");
        this.phase = CricketPhase.FINISHED;

        if (runsA > runsB) {
            this.setWinnerTeamID(this.getTeamAId());
        } else if (runsB > runsA) {
            this.setWinnerTeamID(this.getTeamBId());
        }
        // winnerTeamID stays null for a league draw
    }

    private void validateActiveInningsPhase() {
        if (this.phase == CricketPhase.PRE_MATCH
                || this.phase == CricketPhase.INNINGS_BREAK
                || this.phase == CricketPhase.FINISHED) {
            throw new IllegalStateException("Cannot update score during phase: " + this.phase);
        }
    }

    public String getDisplayOvers(int balls) {
        return (balls / 6) + "." + (balls % 6);
    }
}