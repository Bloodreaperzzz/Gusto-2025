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
    private Lawn_Tennis_Rubber singles;
    private Lawn_Tennis_Rubber doubles;
    private Lawn_Tennis_Rubber reverse_singles;
    private int number_of_sets;
    private MatchState currentState = MatchState.NONE;

    private Game currentGame;
    private Tie_breaker currentTieBreaker;
  public Lawn_Tennis_match(int number_of_sets)
  {
      singles=new Lawn_Tennis_Rubber("Singles",number_of_sets);
      doubles=new Lawn_Tennis_Rubber("Doubles",number_of_sets);
      reverse_singles=new Lawn_Tennis_Rubber("Reverse Singles",number_of_sets);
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





}