package com.Backend.Backend.Models.Match_formats.Table_tennis;

import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;

@Data
public class TT_Set {
    private int scoreA=0;
    private int scoreB=0;
    private MatchStatus Statusset=MatchStatus.NOT_STARTED;
}
