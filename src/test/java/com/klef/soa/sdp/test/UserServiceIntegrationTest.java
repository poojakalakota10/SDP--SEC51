package com.klef.soa.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
public class UserServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DiscoveryClient discoveryClient;

    // Common method: Login and get JWT token.
    private String getJWTToken() throws Exception {

        String loginRequest =
                "{"
                + "\"email\":\"admin@gmail.com\","
                + "\"password\":\"admin\""
                + "}";

        MvcResult result = mockMvc.perform(
                post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(response);
        JsonNode tokenNode = jsonNode.get("token");

        assertNotNull(tokenNode, "JWT token was not generated");

        String token = tokenNode.asText();

        assertFalse(token.isBlank(), "JWT token is empty");

        return token;
    }

    // TEST CASE 1: Valid workflow - Login -> JWT -> Protected API -> Success.
    @Test
    void testValidWorkflow() throws Exception {

        System.out.println("\n==========================================");
        System.out.println("TEST CASE 1 : VALID WORKFLOW");
        System.out.println("==========================================");

        String token = getJWTToken();

        System.out.println("JWT generated successfully");

        MvcResult result = mockMvc.perform(
                get("/user/displayall")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        System.out.println("Protected API : /user/displayall");
        System.out.println("Status Code : " + result.getResponse().getStatus());
        System.out.println("Response : " + response);

        assertNotNull(response);
        assertFalse(response.isBlank());

        System.out.println("TC-1 PASSED : Valid credentials -> JWT -> Protected API -> Success");
    }

    // TEST CASE 2: Invalid JWT - Expected 401 Unauthorized.
    @Test
    void testInvalidJWT() throws Exception {

        System.out.println("\n==========================================");
        System.out.println("TEST CASE 2 : INVALID JWT");
        System.out.println("==========================================");

        MvcResult result = mockMvc.perform(
                get("/user/displayall")
                        .header("Authorization", "Bearer invalid-jwt-token"))
                .andReturn();

        int statusCode = result.getResponse().getStatus();
        String response = result.getResponse().getContentAsString();

        System.out.println("Status Code : " + statusCode);
        System.out.println("Response : " + response);

        assertEquals(401, statusCode);

        System.out.println("TC-2 PASSED : INVALID JWT -> 401");
    }

    // TEST CASE 3: No JWT token - Expected 401 Unauthorized.
    @Test
    void testNoJWTToken() throws Exception {

        System.out.println("\n==========================================");
        System.out.println("TEST CASE 3 : NO JWT TOKEN");
        System.out.println("==========================================");

        MvcResult result = mockMvc.perform(
                get("/user/displayall"))
                .andReturn();

        int statusCode = result.getResponse().getStatus();
        String response = result.getResponse().getContentAsString();

        System.out.println("Status Code : " + statusCode);
        System.out.println("Response : " + response);

        assertEquals(401, statusCode);

        System.out.println("TC-3 PASSED : NO JWT -> 401");
    }

    // TEST CASE 4: Load balancing through UserService -> EventService.
    // At least two EventService instances must be registered in Eureka.
    @Test
    void testLoadBalancing() throws Exception {

        System.out.println("\n==========================================");
        System.out.println("TEST CASE 4 : EVENT SERVICE LOAD BALANCING");
        System.out.println("==========================================");

        List<ServiceInstance> instances =
                discoveryClient.getInstances("EventService");

        System.out.println("EventService instances registered in Eureka:");

        for (ServiceInstance instance : instances) {
            System.out.println("Instance : " + instance.getInstanceId());
            System.out.println("Host     : " + instance.getHost());
            System.out.println("Port     : " + instance.getPort());
            System.out.println("URI      : " + instance.getUri());
            System.out.println("--------------------------------");
        }

        assertTrue(
                instances.size() >= 2,
                "At least two EventService instances must be running");

        String token = getJWTToken();

        for (int i = 1; i <= 10; i++) {
            MvcResult result = mockMvc.perform(
                    get("/user/allevents")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();

            System.out.println("Request " + i
                    + " | Status : " + result.getResponse().getStatus()
                    + " | Response : " + result.getResponse().getContentAsString());
        }

        System.out.println("TC-4 COMPLETED : UserService -> Feign -> Eureka -> LoadBalancer -> EventService");
    }

    // TEST CASE 5: Service discovery / instance failure.
    // Manual setup: start two EventService instances, stop one, wait for Eureka update,
    // then run this test. The remaining instance should handle the request.
    @Test
    void testServiceDiscoveryFailure() throws Exception {

        System.out.println("\n==========================================");
        System.out.println("TEST CASE 5 : EVENT SERVICE INSTANCE FAILURE");
        System.out.println("==========================================");

        List<ServiceInstance> instances =
                discoveryClient.getInstances("EventService");

        System.out.println("Currently available EventService instances:");

        for (ServiceInstance instance : instances) {
            System.out.println(instance.getInstanceId() + " -> " + instance.getUri());
        }

        assertTrue(
                instances.size() >= 1,
                "At least one EventService instance must be available");

        String token = getJWTToken();

        MvcResult result = mockMvc.perform(
                get("/user/allevents")
                        .header("Authorization", "Bearer " + token))
                .andReturn();

        int statusCode = result.getResponse().getStatus();
        String response = result.getResponse().getContentAsString();

        System.out.println("Status Code : " + statusCode);
        System.out.println("Response : " + response);

        assertEquals(200, statusCode);

        System.out.println("TC-5 PASSED : Request handled by an available EventService instance");
    }

    // TEST CASE 6: BookingService communication through UserService.
    @Test
    void testDisplayBookingsByUserId() throws Exception {

        System.out.println("\n==========================================");
        System.out.println("TEST CASE 6 : BOOKING SERVICE COMMUNICATION");
        System.out.println("==========================================");

        String token = getJWTToken();

        MvcResult result = mockMvc.perform(
                get("/user/displaybookingbyuserid")
                        .param("userid", "12")
                        .header("Authorization", "Bearer " + token))
                .andReturn();

        int statusCode = result.getResponse().getStatus();

        System.out.println("Status Code : " + statusCode);
        System.out.println("Response : " + result.getResponse().getContentAsString());

        assertEquals(200, statusCode);
    }

    // TEST CASE 7: Public test API.
    @Test
    void testPublicTestApi() throws Exception {

        mockMvc.perform(get("/user/test"))
                .andExpect(status().isOk())
                .andExpect(content().string("Test API Call"));
    }
}
