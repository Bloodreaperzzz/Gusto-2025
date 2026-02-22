package com.Backend.Backend.Models.Match_formats.Badminton;

import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;

@Data
public class Badminton_set {
    private int scoreA;
    private int scoreB;
    private MatchStatus setstatus;
}