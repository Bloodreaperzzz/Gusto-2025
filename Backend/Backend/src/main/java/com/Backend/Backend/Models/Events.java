package com.Backend.Backend.Models;

import com.Backend.Backend.Models.Enums.Gender;
import com.Backend.Backend.Models.Enums.MatchStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
@Document(collection = "events")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Events {
    private String eventName;
    @Id
    private String id;
    private String sportsId;
    private LocalDateTime localDateTime;
    private int day;
    private MatchStatus eventStatus;
    private Gender gender;




}
