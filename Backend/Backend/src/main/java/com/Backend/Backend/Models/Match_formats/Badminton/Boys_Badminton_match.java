package com.Backend.Backend.Models.Match_formats.Badminton;

import com.Backend.Backend.Models.Enums.Gender;
import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Boys_Badminton_match extends Badminton_match{
    private Badminton_rubber firstSingles;
    private Badminton_rubber secondSingles;
    private Badminton_rubber firstDoubles;
    private Badminton_rubber thirdSingles;
    private Badminton_rubber secondDoubles;
    public Boys_Badminton_match()
    {
        this.setGender(Gender.BOYS);
        this.firstSingles=new Badminton_rubber();
        this.firstSingles.setRubberName("1st Singles");
        this.firstSingles.setRubberStatus(MatchStatus.NOT_STARTED);
        this.firstDoubles=new Badminton_rubber();
        this.firstDoubles.setRubberName("1st Doubles");
        this.firstDoubles.setRubberStatus(MatchStatus.NOT_STARTED);
        this.secondSingles=new Badminton_rubber();
        this.secondSingles.setRubberName("2nd Singles");
        this.secondSingles.setRubberStatus(MatchStatus.NOT_STARTED);
        this.secondDoubles=new Badminton_rubber();
        this.secondDoubles.setRubberName("2nd Doubles");
        this.secondDoubles.setRubberStatus(MatchStatus.NOT_STARTED);
        this.thirdSingles=new Badminton_rubber();
        this.thirdSingles.setRubberName("3rd Singles");
        this.thirdSingles.setRubberStatus(MatchStatus.NOT_STARTED);
    }
}
