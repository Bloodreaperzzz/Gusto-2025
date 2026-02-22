package com.Backend.Backend.Models.Match_formats.Volleyball;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VolleyballSet {
    private int setNumber;
    private int scoreA = 0;
    private int scoreB = 0;
    private boolean isFinished = false;
}