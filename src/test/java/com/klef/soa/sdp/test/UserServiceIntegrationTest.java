package com.klef.soa.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


@SpringBootTest
@AutoConfigureMockMvc
public class UserServiceIntegrationTest
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    // =========================================================
    // COMMON METHOD
    // LOGIN AND GET JWT TOKEN
    // =========================================================

    private String getJWTToken() throws Exception
    {
        String email = "admin@gmail.com";
        String password = "admin";

        String loginRequest =
                "{"
                + "\"email\":\"" + email + "\","
                + "\"password\":\"" + password + "\""
                + "}";

        MvcResult result =
                mockMvc.perform(
                        post("/user/login")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(loginRequest)
                )
                .andExpect(status().isOk())
                .andReturn();

        String response =
                result.getResponse()
                        .getContentAsString();

        JsonNode jsonNode =
                objectMapper.readTree(response);

        JsonNode tokenNode =
                jsonNode.get("token");

        assertNotNull(
                tokenNode,
                "JWT token was not generated"
        );

        String token =
                tokenNode.asText();

        assertFalse(
                token.isBlank(),
                "JWT token is empty"
        );

        return token;
    }


    // =========================================================
    // TEST CASE 1
    // VALID LOGIN → JWT → PROTECTED API
    // =========================================================

    @Test
    void testValidWorkflow() throws Exception
    {
        System.out.println();
        System.out.println(
                "=========================================="
        );
        System.out.println(
                "TEST CASE 1 : VALID JWT WORKFLOW"
        );
        System.out.println(
                "=========================================="
        );

        // STEP 1 : LOGIN
        String token = getJWTToken();

        System.out.println(
                "JWT generated successfully"
        );


        // STEP 2 : ACCESS PROTECTED API
        MvcResult result =
                mockMvc.perform(
                        get("/user/displayall")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk())
                .andReturn();


        String response =
                result.getResponse()
                        .getContentAsString();

        System.out.println(
                "Status Code: "
                + result.getResponse().getStatus()
        );

        System.out.println(
                "Response: " + response
        );

        assertNotNull(response);
        assertFalse(response.isBlank());

        System.out.println(
                "TC-1 PASSED"
        );
    }


    // =========================================================
    // TEST CASE 2
    // INVALID JWT
    // =========================================================

    @Test
    void testInvalidJWT() throws Exception
    {
        String invalidToken =
                "invalid-jwt-token";

        MvcResult result =
                mockMvc.perform(
                        get("/user/displayall")
                                .header(
                                        "Authorization",
                                        "Bearer " + invalidToken
                                )
                )
                .andReturn();

        int status =
                result.getResponse().getStatus();

        System.out.println(
                "Status Code: " + status
        );

        assertEquals(401, status);

        System.out.println(
                "TC-2 PASSED : INVALID JWT → 401"
        );
    }


    // =========================================================
    // TEST CASE 3
    // NO JWT TOKEN
    // =========================================================

    @Test
    void testNoJWTToken() throws Exception
    {
        MvcResult result =
                mockMvc.perform(
                        get("/user/displayall")
                )
                .andReturn();

        int status =
                result.getResponse().getStatus();

        System.out.println(
                "Status Code: " + status
        );

        assertEquals(401, status);

        System.out.println(
                "TC-3 PASSED : NO JWT → 401"
        );
    }


    // =========================================================
    // TEST CASE 4
    // PUBLIC API
    // =========================================================

    @Test
    void testPublicTestApi() throws Exception
    {
        MvcResult result =
                mockMvc.perform(
                        get("/user/test")
                )
                .andExpect(status().isOk())
                .andReturn();

        System.out.println(
                "Response: "
                + result.getResponse()
                        .getContentAsString()
        );

        System.out.println(
                "TC-4 PASSED : PUBLIC API"
        );
    }
}