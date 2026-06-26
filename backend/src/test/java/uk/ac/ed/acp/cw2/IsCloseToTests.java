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
public class IsCloseToTests {
    @Autowired
    private MockMvc mockMvc;

    @Test //True case for isCloseTo
    public void IsCloseToTestTrue() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 },
                  "position2": { "lng": -3.192473, "lat": 55.946217 }
                }
                """;
        mockMvc.perform(
                post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test //False case for isCloseTo
    public void IsCloseToTestFalse() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 },
                  "position2": { "lng": -3.192473, "lat": 55.945233 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isCloseTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test //Valid false case where extras in input should be ignored
    public void IsCloseToTestValidWithExtra() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 },
                  "extras": "extra should be ignored",
                  "position2": { "lng": -3.192473, "lat": 55.945233 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isCloseTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test //invalid case for isCloseTo with wrong input type
    public void IsCloseToTestWrongInputType() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": "wrong type" },
                  "position2": { "lng": -3.192473, "lat": 55.945233 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isCloseTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //invalid case for isCloseTo where position2 is missing
    public void IsCloseToTestMissingPosition() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isCloseTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //invalid case for isCloseTo where 2nd longitude is missing
    public void IsCloseToTestMissingLng() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 55.946233 },
                  "position2": { "lat": 55.946217 }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isCloseTo")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }
}
