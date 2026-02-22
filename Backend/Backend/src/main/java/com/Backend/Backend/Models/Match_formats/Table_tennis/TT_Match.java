package com.Backend.Backend.Models.Match_formats.Table_tennis;

import com.Backend.Backend.Models.Match;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;
@Data
@EqualsAndHashCode(callSuper = true)
public class TT_Match extends Match {
    private List<TT_Game> games=new ArrayList<>();
    private int gamesWonA=0;
    private int gamesWonB=0;
    private boolean isKnockoutStage;
    public TT_Match(boolean isKnockoutStage)
    {
        this.isKnockoutStage=isKnockoutStage;
        for(int i=0;i<5;i++)
        {
            games.add(new TT_Game(isKnockoutStage?5:3));
        }
    }
}
