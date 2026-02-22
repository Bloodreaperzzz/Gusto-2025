package com.Backend.Backend.Models.Match_formats.Volleyball;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class Volleyball_match extends Match {

    private boolean knockout = false;

    private List<VolleyballSet> sets = new ArrayList<>();
    private int setsWonA = 0;
    private int setsWonB = 0;

    public void startMatch() {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.NOT_STARTED) {
            throw new IllegalStateException("Match is not in scheduled state.");
        }
        // Create the first set on start
        VolleyballSet firstSet = new VolleyballSet(1, 0, 0, false);
        sets.add(firstSet);
        // Updated: String to Enum set
        this.setStatus(MatchStatus.IN_PROGRESS);
    }

    public void addPoint(String teamId) {
        // Updated: String to Enum check
        if (this.getStatus() != MatchStatus.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress.");
        }

        VolleyballSet currentSet = getCurrentActiveSet();

        if (teamId.equals(this.getTeamAId())) {
            currentSet.setScoreA(currentSet.getScoreA() + 1);
        } else if (teamId.equals(this.getTeamBId())) {
            currentSet.setScoreB(currentSet.getScoreB() + 1);
        } else {
            throw new IllegalArgumentException("Invalid team ID: " + teamId);
        }

        checkSetCompletion(currentSet);
    }

    public void correctSetScore(int setNumber, int scoreA, int scoreB) {
        // Updated: String to Enum check
        if (this.getStatus() == MatchStatus.COMPLETED) {
            throw new IllegalStateException("Cannot correct score of a completed match.");
        }
        if (scoreA < 0 || scoreB < 0) {
            throw new IllegalArgumentException("Scores cannot be negative.");
        }
        if (setNumber < 1 || setNumber > sets.size()) {
            throw new IllegalArgumentException("Invalid set number: " + setNumber);
        }

        VolleyballSet set = sets.stream()
                .filter(s -> s.getSetNumber() == setNumber)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Set not found: " + setNumber));

        if (set.isFinished()) {
            throw new IllegalStateException("Cannot correct score of a finished set.");
        }

        set.setScoreA(scoreA);
        set.setScoreB(scoreB);
    }

    private void checkSetCompletion(VolleyballSet set) {
        // Standard Volleyball: Deciding set (3rd for League, 5th for Knockout) is to 15 points
        int targetPoints = (set.getSetNumber() == getMaxSets()) ? 15 : 25;
        int sA = set.getScoreA();
        int sB = set.getScoreB();

        // Win condition: reach target points AND lead by at least 2
        boolean teamAWins = sA >= targetPoints && (sA - sB) >= 2;
        boolean teamBWins = sB >= targetPoints && (sB - sA) >= 2;

        if (teamAWins || teamBWins) {
            set.setFinished(true);

            if (teamAWins) {
                setsWonA++;
            } else {
                setsWonB++;
            }
            checkMatchOver();
        }
    }

    private void checkMatchOver() {
        int setsToWin = knockout ? 3 : 2;

        if (setsWonA == setsToWin) {
            // Updated: String to Enum set
            this.setStatus(MatchStatus.COMPLETED);
            this.setWinnerTeamID(this.getTeamAId());
        } else if (setsWonB == setsToWin) {
            // Updated: String to Enum set
            this.setStatus(MatchStatus.COMPLETED);
            this.setWinnerTeamID(this.getTeamBId());
        } else {
            // Match not over, create next set
            if (sets.size() < getMaxSets()) {
                VolleyballSet nextSet = new VolleyballSet(sets.size() + 1, 0, 0, false);
                sets.add(nextSet);
            }
        }
    }

    private VolleyballSet getCurrentActiveSet() {
        return sets.stream()
                .filter(s -> !s.isFinished())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No active set found. Match may be over."));
    }

    private int getMaxSets() {
        return knockout ? 5 : 3;
    }
}