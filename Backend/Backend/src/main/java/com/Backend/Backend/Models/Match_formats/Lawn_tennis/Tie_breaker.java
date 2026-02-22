package com.Backend.Backend.Models.Match_formats.Lawn_tennis;

import lombok.Getter;

@Getter
public class Tie_breaker {
    private int team1points=0;
    private int team2points=0;
    private boolean tiebreakerOver=false;
    private int winner=-1;
    private final int targetPoints;
    public Tie_breaker()
    {
        this.targetPoints=7;

    }
    public Tie_breaker (int targetPoints)
    {
        if(targetPoints<1)
        {
            throw new IllegalArgumentException("Target points must be positive");
        }
        this.targetPoints=targetPoints;
    }
    public void  winPoint(int team)
    {
        if(tiebreakerOver){
            throw new IllegalStateException("Tiebreak already finished");

        }
        if(team==1)
            team1points++;
        else if (team==2)team2points++;
        else
            throw new IllegalArgumentException("Invalid team number");
        checkWinner();

    }
    private void checkWinner()
    {
        if(team1points>=targetPoints||team2points>=targetPoints)
        {
            int difference=team1points-team2points;
            if(difference>=2)
            {
                tiebreakerOver=true;
                winner=1;

            }
            else if(difference<=-2)
            {
                tiebreakerOver=true;
                winner=2;

            }
        }
    }
    public String getScore()
    {
        if(tiebreakerOver)
        {
            return "Winner Team "+winner+ " (" + team1points + "-" + team2points + ")";
        }
        return team1points+"-"+team2points;
    }
    public void resetTieBreak() {
        team1points = 0;
        team2points = 0;
        tiebreakerOver = false;
        winner = -1;
    }
}
