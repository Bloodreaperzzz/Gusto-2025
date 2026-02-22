package com.Backend.Backend.Models.Match_formats.Badminton;

import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Badminton_rubber {
    private String rubberName;
    private List<Badminton_set> sets=new ArrayList<>(3);
    private MatchStatus rubberStatus;
    private int winner;

}
