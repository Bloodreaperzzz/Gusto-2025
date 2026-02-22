package com.Backend.Backend.Models.Match_formats.Lawn_tennis;

import com.Backend.Backend.Models.Enums.MatchStatus;
import com.Backend.Backend.Models.Match_formats.Badminton.Badminton_set;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
public class Lawn_Tennis_Rubber {
    private String Rubbername;

    private List<Tennis_set> sets;
    private MatchStatus rubberStatus= MatchStatus.NOT_STARTED;
    private int winner;
    Lawn_Tennis_Rubber(String s,int n)
    {
        sets=new ArrayList<>(n);
        Rubbername=s;
    }
}
