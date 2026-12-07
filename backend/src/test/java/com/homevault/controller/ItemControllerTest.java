package com.homevault.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String aliceToken;
    private String bobToken;

    @BeforeEach
    void setUp() throws Exception {
        aliceToken = register("Alice");
        bobToken = register("Bob");
    }

    @Test
    void deleteItem_returns403ForSomeoneElsesItem() throws Exception {
        long itemId = createItem(aliceToken, "{\"name\": \"Passport\"}");

        mockMvc.perform(delete("/items/" + itemId).header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Not authorised to delete this item"));
    }

    @Test
    void deleteItem_returns404WhenItemDoesNotExist() throws Exception {
        mockMvc.perform(delete("/items/999999").header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Item not found"));
    }

    @Test
    void createItem_returns403ForHouseholdCallerIsNotIn() throws Exception {
        String res = mockMvc.perform(post("/households")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Alice's Home\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long householdId = ((Number) JsonPath.read(res, "$.id")).longValue();

        mockMvc.perform(post("/items")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Spam\", \"householdId\": " + householdId + "}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteItem_worksForOwner() throws Exception {
        long itemId = createItem(aliceToken, "{\"name\": \"Old Phone\"}");

        mockMvc.perform(delete("/items/" + itemId).header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk());
    }

    // unique email per call so tests don't collide in the shared H2 db
    private String register(String name) throws Exception {
        String email = name.toLowerCase() + "-" + UUID.randomUUID() + "@test.com";
        String res = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"" + name + "\", \"email\": \"" + email + "\", \"password\": \"password123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(res, "$.token");
    }

    private long createItem(String token, String body) throws Exception {
        String res = mockMvc.perform(post("/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(res, "$.id")).longValue();
    }
}
