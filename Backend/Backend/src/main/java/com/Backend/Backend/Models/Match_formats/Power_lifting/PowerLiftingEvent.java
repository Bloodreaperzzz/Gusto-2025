package com.Backend.Backend.Models.Match_formats.Power_lifting;

import com.Backend.Backend.Models.Events;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PowerLiftingEvent extends Events {
    private String category;
    private List<Weights> participants=new ArrayList<>();
    public PowerLiftingEvent(String category)
    {
        this.category=category;

    }


}
