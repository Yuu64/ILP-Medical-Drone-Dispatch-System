package uk.ac.ed.acp.cw2;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;


import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
class AcpCw2ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {

    }

    @Test // get UID test case
    void getUidTest() throws Exception {
        mockMvc.perform(get("/api/v1/uid"))
                .andExpect(status().isOk())
                .andExpect(content().string("s2475254"));
    }

    @Test
    void testPathCalculationSpeed() throws Exception {
        String json = """
                [
                    {
                  "id": 123,
                  "date": "2025-12-22",
                  "time": "14:30",
                  "requirements": {
                    "capacity": 0.75,
                    "cooling": false,
                    "heating": true,
                    "maxCost": 13.5
                  },
                
                  "delivery": {
                    	"lng": -3.186,
                    	"lat": 55.944
                  }
                },
                {
                  "id": 234,
                  "date": "2025-12-22",
                  "time": "14:30",
                  "requirements": {
                    "capacity": 0.75,
                    "cooling": false,
                    "heating": true,
                    "maxCost": 13.5
                  },
                
                  "delivery": {
                    	"lng": -3.177,
                    	"lat": 55.981
                  }
                }
                ]
            """;

        long start = System.nanoTime();

        mockMvc.perform(
                        post("/api/v1/calcDeliveryPath")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk());

        long end = System.nanoTime();
        long durationMs = (end - start) / 1_000_000;

        long maxAllowedMs = 30000; // 30 seconds max according to spec
        assertTrue(durationMs < maxAllowedMs,
                "Request took " + durationMs + "ms, expected < " + maxAllowedMs + "ms");
    }

    @Test
    void testPathCalculationSpeedComplex() throws Exception {
        String json = """
                [
                    {
                  "id": 123,
                  "date": "2025-12-22",
                  "time": "14:30",
                  "requirements": {
                    "capacity": 0.75,
                    "cooling": false,
                    "heating": true,
                    "maxCost": 13.5
                  },
                
                  "delivery": {
                    	"lng": -3.186,
                    	"lat": 55.944
                  }
                },
                {
                  "id": 234,
                  "date": "2025-12-22",
                  "time": "14:30",
                  "requirements": {
                    "capacity": 0.75,
                    "cooling": false,
                    "heating": true,
                    "maxCost": 13.5
                  },
                
                  "delivery": {
                    	"lng": -3.177,
                    	"lat": 55.981
                  }
                },
                {
                  "id": 345,
                  "date": "2025-12-22",
                  "time": "11:00",
                  "requirements": {
                    "capacity": 0.75,
                    "cooling": false,
                    "heating": true,
                    "maxCost": 13.5
                  },
                
                  "delivery": {
                    	"lng": -3.137,
                    	"lat": 55.941
                  }
                },
                {
                  "id": 456,
                  "date": "2025-12-22",
                  "time": "11:00",
                  "requirements": {
                    "capacity": 0.75,
                    "cooling": false,
                    "heating": true,
                    "maxCost": 13.5
                  },
                
                  "delivery": {
                    	"lng": -3.157,
                    	"lat": 55.961
                  }
                },
                {
                  "id": 567,
                  "date": "2025-12-22",
                  "time": "11:00",
                  "requirements": {
                    "capacity": 0.75,
                    "cooling": false,
                    "heating": true,
                    "maxCost": 13.5
                  },
                
                  "delivery": {
                    	"lng": -3.207,
                    	"lat": 55.931
                  }
                }
                ]
            """;

        long start = System.nanoTime();

        mockMvc.perform(
                        post("/api/v1/calcDeliveryPath")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk());

        long end = System.nanoTime();
        long durationMs = (end - start) / 1_000_000;

        long maxAllowedMs = 30000; // 30 seconds max according to spec
        assertTrue(durationMs < maxAllowedMs,
                "Request took " + durationMs + "ms, expected < " + maxAllowedMs + "ms");
    }

    @Test
    void distanceToOutOfBounds() throws Exception {
        String json = """
                {
                  "position1": { "lng": -3.192473, "lat": 60},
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

}
