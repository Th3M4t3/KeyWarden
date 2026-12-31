package dev.keywarden.proxy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProxyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rejectsInvalidUrl() throws Exception {
        mockMvc.perform(post("/proxy")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"method": "GET", "url": "banana"}
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Invalid URL format"));
    }

    @Test
    void rejectInvalidMethod() throws Exception{
        mockMvc.perform(post("/proxy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"method": "BANANA", "url": "https://api.github.com/zen"}
                            """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Incorrect method"));
    }

    @Test
    void rejectMissingURL() throws Exception{
        mockMvc.perform(post("/proxy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"method": "GET", "url": ""}
                            """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("The URL is required."));
    }
}
