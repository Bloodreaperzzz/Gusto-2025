package com.Backend.Backend.Models.Match_formats.Table_tennis;

import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public class TT_Game {
    private List<TT_Set>sets=new ArrayList<>();
    private int maxSets;
  private MatchStatus gamestatus=MatchStatus.NOT_STARTED;
    public TT_Game(int bestOf)
    {
        this.maxSets=bestOf;
        for(int i=0;i<bestOf;i++)
        {
            TT_Set set=new TT_Set();
            set.setStatusset(MatchStatus.NOT_STARTED);
            this.sets.add(set);
        }
    }
}
