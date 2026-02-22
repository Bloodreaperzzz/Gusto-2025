package com.Backend.Backend.Models.Match_formats.Badminton;

import com.Backend.Backend.Models.Match;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Badminton_match extends Match {
    private int totalRubbersA=0;
    private int totalRubbersB=0;

}
