package com.Backend.Backend.Models.Match_formats.Lawn_tennis;

import com.Backend.Backend.Models.Match;
import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.TypeAlias;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TypeAlias("lawn_tennis_match")
public class Lawn_Tennis_match extends Match {
    private int singles_winner=-1;
    private int doubles_winner=-1;
    private int reverse_singles_winner=-1;
    private int number_of_sets = 3;
    private List<Tennis_set> singles_set;
  private List<Tennis_set> doubles_set;
  private List<Tennis_set> reverse_set;
    private MatchState currentState = MatchState.NONE;

    private Game currentGame;
    private Tie_breaker currentTieBreaker;
  public Lawn_Tennis_match(int number_of_sets)
  {
      this.number_of_sets = number_of_sets;

      singles_set = new ArrayList<>();
      doubles_set = new ArrayList<>();
      reverse_set = new ArrayList<>();

      for (int i = 0; i < number_of_sets; i++) {
          singles_set.add(new Tennis_set());
          doubles_set.add(new Tennis_set());
          reverse_set.add(new Tennis_set());
      }
  }
  public void startGame()
  {
      currentState = MatchState.GAME;
      currentGame = new Game();
      currentTieBreaker = null;
  }
    public void startTieBreaker() {
        currentState = MatchState.TIEBREAKER;
        currentTieBreaker = new Tie_breaker();
        currentGame = null;
    }
    public void endCurrentPlay() {
        currentState = MatchState.NONE;
        currentGame = null;
        currentTieBreaker = null;
    }
    public void finalise()
    {
        int a=0;
        int b=0;
        if(singles_winner==1)
            a++;
        else if(singles_winner==2) b++;
        if(doubles_winner==1)
            a++;
        else if(doubles_winner==2)
            b++;
        if(reverse_singles_winner==1)
            a++;
        else if(reverse_singles_winner==2)
            b++;
        this.setStatus(MatchStatus.COMPLETED);
        if(a>b)
            this.setWinnerTeamID(this.getTeamAId());
        else
            this.setWinnerTeamID(this.getTeamBId());

    }




}