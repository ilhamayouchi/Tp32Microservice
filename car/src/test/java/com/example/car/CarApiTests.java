package com.example.car;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class CarApiTests {
    @Autowired MockMvc mvc;
    @Autowired RestTemplate restTemplate;

    @Test
    void enrichitUneVoitureAvecSonClient() throws Exception {
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        server.expect(requestTo("http://localhost:8888/SERVICE-CLIENT/api/client"))
              .andRespond(withSuccess("""
                  [{"id":1,"nom":"Amine SAFI","age":23}]
                  """, MediaType.APPLICATION_JSON));
        mvc.perform(get("/api/car"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0].brand").isNotEmpty())
           .andExpect(jsonPath("$[0].client.nom").value("Amine SAFI"));
        server.verify();
    }
}
