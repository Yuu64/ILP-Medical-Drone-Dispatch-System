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
public class IsInRegionTests {
    @Autowired
    private MockMvc mockMvc;

    @Test //False case for isInRegion
    public void isInRegionTestFalse() throws Exception {
        String json = """
                {
                   "position": {
                     "lng": 1.234,
                     "lat": 1.222
                   },
                   "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                 }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test //False case for isInRegion, with extras that should be ignored
    public void isInRegionTestValidWithExtra() throws Exception {
        String json = """
                {
                   "position": {
                     "lng": 1.234,
                     "lat": 1.222
                   },
                   "extras":
                   "extra stuff should be ignored"
                   ,
                   "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                 }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test //True case for isInRegion
    public void isInRegionTestTrue() throws Exception {
        String json = """
                {
                  "position": {
                    "lng": -3.188,
                    "lat": 55.9445
                  },
                  "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test //True edge case for isInRegion, where the current point is directly on the border of the polygon
    public void isInRegionTestTrueEdge() throws Exception {
        String json = """
                {
                  "position": {
                    "lng": -3.192473,
                    "lat": 55.944
                  },
                  "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test //case where the polygon doesnt close
    public void isInRegionTestPolygonDoesNotClose() throws Exception {
        String json = """
                {
                  "position": {
                    "lng": -3.192473,
                    "lat": 55.944
                  },
                  "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233}
                    ]
                  }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //case where the polygon is invalid
    public void isInRegionTestInvalidPolygon() throws Exception {
        String json = """
                {
                  "position": {
                    "lng": -3.192473,
                    "lat": 55.944
                  },
                  "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //case where the Position field is missing
    public void isInRegionTestMissingPosition() throws Exception {
        String json = """
                {
                  "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //case where the Region field is missing
    public void isInRegionTestMissingRegion() throws Exception {
        String json = """
                {
                  "position": {
                    "lng": -3.188,
                    "lat": 55.9445
                  }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //case where the first lng field is missing
    public void isInRegionTestMissingLng() throws Exception {
        String json = """
                {
                  "position": {
                    "lat": 55.9445
                  },
                  "region": {
                    "name": "central",
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //case where the region name is missing
    public void isInRegionTestMissingName() throws Exception {
        String json = """
                {
                  "position": {
                    "lng": -3.188,
                    "lat": 55.9445
                  },
                  "region": {
                    "vertices": [
                      {"lng": -3.192473, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.942617},
                      {"lng": -3.184319, "lat": 55.946233},
                      {"lng": -3.192473, "lat": 55.946233}
                    ]
                  }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    @Test //case where the vertices field is missing
    public void isInRegionTestMissingVertices() throws Exception {
        String json = """
                {
                  "position": {
                    "lng": -3.188,
                    "lat": 55.9445
                  },
                  "region": {
                    "name": "central"
                  }
                """;
        mockMvc.perform(
                        post("/api/v1/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }
}
