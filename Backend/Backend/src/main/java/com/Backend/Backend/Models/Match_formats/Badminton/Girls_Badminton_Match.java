package com.Backend.Backend.Models.Match_formats.Badminton;

import com.Backend.Backend.Models.Enums.Gender;
import com.Backend.Backend.Models.Enums.MatchStatus;

public class Girls_Badminton_Match extends Badminton_match {
    private Badminton_rubber firstSingles;
    private Badminton_rubber secondSingles;
    private Badminton_rubber firstDoubles;
    public Girls_Badminton_Match()
    {
        this.setGender(Gender.GIRLS);
        this.firstSingles=new Badminton_rubber();
        this.firstSingles.setRubberName("1st Singles");
        this.firstSingles.setRubberStatus(MatchStatus.NOT_STARTED);
        this.firstDoubles=new Badminton_rubber();
        this.firstDoubles.setRubberName("1st Doubles");
        this.firstDoubles.setRubberStatus(MatchStatus.NOT_STARTED);
        this.secondSingles=new Badminton_rubber();
        this.secondSingles.setRubberName("2nd Singles");
        this.secondSingles.setRubberStatus(MatchStatus.NOT_STARTED);

    }
}
