package com.Backend.Backend.Models.Match_formats.Chess;

import com.Backend.Backend.Models.Enums.BoardResult;
import com.Backend.Backend.Models.Enums.MatchStatus;
import com.Backend.Backend.Models.Match;
import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
@Data
public class ChessMatch extends Match {
    private List<BoardResult> boards = new ArrayList<>(Arrays.asList(null, null, null, null));
    private boolean tiebreaker = false;
    private List<BoardResult> tiebreakerBoards = new ArrayList<>(Arrays.asList(null, null, null, null));

    public double getTeamAScore() {
        return calculateScore(boards,true);
    }
    public double getTeamBScore(){
        return calculateScore(boards,false);
    }
    public double tieGetTeamAScore()
    {
        return calculateScore(tiebreakerBoards,true);
    }
    public double tieGetTeamBScore()
    {
        return calculateScore(tiebreakerBoards,false);
    }


    private double calculateScore(List<BoardResult> b,boolean isA) {
        double score=0;
            for(BoardResult r:b)
            {
    if(r==null)
        continue;;
        if(r==BoardResult.DRAW)
            score+=0.5;
        else if(isA && r== BoardResult.TEAM_A_WON)score+=1;
        else if(!isA && r==BoardResult.TEAM_B_WON)score+=1;
            }
            return score;
    }
    public void finalise()
    {
        this.setStatus(MatchStatus.COMPLETED);
        double A=calculateScore(boards,true);
        double B=calculateScore(boards,false);
        if(A>B)
        {
            this.setWinnerTeamID(this.getTeamAId());
        }
        else if(A<B)
        {
            this.setWinnerTeamID(this.getTeamBId());
        }
        else {
            double ta=calculateScore(tiebreakerBoards,true);
            double tb=calculateScore(tiebreakerBoards,false);
            if(ta>tb)
            {
                this.setWinnerTeamID(this.getTeamAId());
            }
            else if (tb>ta)
            {
                this.setWinnerTeamID(this.getTeamBId());
            }



        }
    }

}
