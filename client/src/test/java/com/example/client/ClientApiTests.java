package com.example.client;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ClientApiTests {
    @Autowired MockMvc mvc;

    @Test
    void retourneLesClientsDeDemonstration() throws Exception {
        mvc.perform(get("/api/client"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0].nom").isNotEmpty());
    }
}
