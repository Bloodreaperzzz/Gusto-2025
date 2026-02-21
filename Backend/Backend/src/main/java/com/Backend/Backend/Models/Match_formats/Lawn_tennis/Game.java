package com.Backend.Backend.Models.Match_formats.Lawn_tennis;

import lombok.Data;
import lombok.Getter;

@Getter
public class Game {
    private int team1points=0;
    private int team2points=0;
    private boolean gameOver=false;
    private int winner=-1;
    private static final String[] POINTS={"0","15","30","40"};
    public void winPoint(int team) throws Exception {
        if(gameOver)
        {
            throw new IllegalStateException("Game already finished");
        }
        if(team==1)
            team1points++;
        else if(team==2)
            team2points++;
        else
            throw new IllegalArgumentException("Invalid team number");
        checkGameWinner();
    }
    private void checkGameWinner()
    {
        if(team1points<4&&team2points<4)
        {
            return;
        }
        int difference=team1points-team2points;
        if(difference>=2)
        {
            gameOver=true;
            winner=1;

        }
        else if(difference<=-2)
        {
            gameOver=true;
            winner=2;

        }
    }
    public String getScore()
    {
        if(gameOver)
            return "Game won by team "+winner;
        if(team1points>=3&&team2points>=3)
        {
            if(team1points==team2points)
                return "Deuce";
            if(team1points>team2points)
                return "Advantage Team 1";
            else
                return "Advantage Team 2";
        }
        return POINTS[Math.min(team1points, 3)] + "-" +
                POINTS[Math.min(team2points, 3)];
    }
    public void resetGame()
    {
        team2points=0;
        team1points=0;
        gameOver=false;
        winner=-1;
    }


}
