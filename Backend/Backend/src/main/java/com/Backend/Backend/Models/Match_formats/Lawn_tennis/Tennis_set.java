package com.Backend.Backend.Models.Match_formats.Lawn_tennis;

import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Tennis_set {
    private int team1games;
    private int team2games;
    private boolean tieBreakPlayed=false;
    private int tieBreakTeam1Points;
    private int tieBreakTeam2Points;
    private int winner;
    private MatchStatus set_status=MatchStatus.NOT_STARTED;
}
