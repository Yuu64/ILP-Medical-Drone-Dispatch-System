package uk.ac.ed.acp.cw2;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DistanceToTests {
    @Autowired
    private MockMvc mockMvc;

    @Test // post distanceTo valid case
    void distanceToTestValid() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 },
                  "position2": { "lng": -3.192473, "lat": 55.942617 }
                }
                """;
        String exactExpected = "0.003616000000000952";
        //double roundExpected = Math.round(exactExpected/0.00015) * 0.00015;

        mockMvc.perform(
                        post("/api/v1/distanceTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string(exactExpected));
    }

    @Test // post distanceTo valid case with extra stuff in json
    void distanceToTestValidWithExtra() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 },
                  "extra": "extra stuff that should be ignored",
                  "position2": { "lng": -3.192473, "lat": 55.942617 }
                }
                """;

        mockMvc.perform(
                        post("/api/v1/distanceTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk());
    }

    @Test // post distanceTo invalid case (wrong input type)
    void distanceToTestWrongType() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": "invalid string input for this field"},
                  "position2": { "lng": -3.192473, "lat": 55.942617 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/distanceTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test // post distanceTo invalid case where position2 is missing
    void distanceToTestMissingPosition() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/distanceTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test // post distanceTo invalid case where 2nd longitude is missing
    void distanceToTestMissingLng() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 },
                  "position2": { "lat": 55.942617 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/distanceTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }
}

