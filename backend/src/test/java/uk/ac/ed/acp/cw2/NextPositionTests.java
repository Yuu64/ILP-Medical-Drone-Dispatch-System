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
public class NextPositionTests {
    @Autowired
    private MockMvc mockMvc;

    @Test //valid inputs for nextPosition
    public void NextPositionTestValid() throws Exception {
        String json = """
                {
                    "start": { "lng": -3.192473, "lat": 55.946233 },
                    "angle": 45
                }
                """;
        String expected = "{ \"lng\": -3.1923942017016773, \"lat\": 55.94636063552868 }";

        mockMvc.perform(
                        post("/api/v1/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string(expected));
    }

    @Test //valid inputs for nextPosition with extras
    public void NextPositionTestValidWithExtra() throws Exception {
        String json = """
                {
                    "start": { "lng": -3.192473, "lat": 55.946233 },
                    "extras": "should ignore extras",
                    "angle": 45
                }
                """;

        mockMvc.perform(
                        post("/api/v1/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk());
    }

    @Test //Invalid angle where its not multiples of 22.5
    public void NextPositionTestInvalidAngle() throws Exception {
        String json = """
                {
                    "start": { "lng": -3.192473, "lat": 55.946233 },
                    "angle": 42
                }
                """;

        mockMvc.perform(
                        post("/api/v1/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //missing start field
    public void NextPositionTestMissingStart() throws Exception {
        String json = """
                {
                    "angle": 45
                }
                """;

        mockMvc.perform(
                        post("/api/v1/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //missing angle field
    public void NextPositionTestMissingAngle() throws Exception {
        String json = """
                {
                    "start": { "lng": -3.192473, "lat": 55.946233 }
                }
                """;

        mockMvc.perform(
                        post("/api/v1/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //missing lng field
    public void NextPositionTestMissingLng() throws Exception {
        String json = """
                {
                    "start": { "lat": 55.946233 },
                    "angle": 45
                }
                """;

        mockMvc.perform(
                        post("/api/v1/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }
}
