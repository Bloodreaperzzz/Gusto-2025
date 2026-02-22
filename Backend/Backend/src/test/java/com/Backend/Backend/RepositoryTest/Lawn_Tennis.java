package com.Backend.Backend;

import com.Backend.Backend.Models.Enums.MatchStatus;
import com.Backend.Backend.Models.Match_formats.Lawn_tennis.Lawn_Tennis_match;
import com.Backend.Backend.Repository.MatchRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
class LawnTennisMatchRepositoryTest {

    @Autowired
    private MatchRepository matchRepository;

    @Test
    void testSaveAndRetrieveLawnTennisMatch() {

        // 🔹 Create match
        Lawn_Tennis_match match = new Lawn_Tennis_match(3);

        match.setDay(1);
        match.setSportId("TENNIS");
        match.setTeamAId("TEAM_A");
        match.setTeamBId("TEAM_B");
        match.setStartTime(LocalDateTime.now());
        match.setStatus(MatchStatus.IN_PROGRESS);

        // 🔹 Manually edit set score (frontend simulation)
        match.getSingles_set().get(0).setTeam1games(6);
        match.getSingles_set().get(0).setTeam2games(4);

        match.getDoubles_set().get(0).setTeam1games(3);
        match.getDoubles_set().get(0).setTeam2games(6);

        // 🔹 Save to Mongo
        Lawn_Tennis_match savedMatch =
                (Lawn_Tennis_match) matchRepository.save(match);

        assertNotNull(savedMatch.getId());

        // 🔹 Fetch from Mongo
        Lawn_Tennis_match retrieved =
                (Lawn_Tennis_match) matchRepository
                        .findById(savedMatch.getId())
                        .orElse(null);

        assertNotNull(retrieved);

        // 🔹 Verify values
        assertEquals("TEAM_A", retrieved.getTeamAId());
        assertEquals(6, retrieved.getSingles_set().get(0).getTeam1games());
        assertEquals(4, retrieved.getSingles_set().get(0).getTeam2games());
        assertEquals(MatchStatus.IN_PROGRESS, retrieved.getStatus());
    }
}