package com.klef.ms.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.dto.EventRequest;
import com.klef.ms.dto.EventResponse;
import com.klef.ms.service.EventService;

@WebMvcTest(EventController.class)
class EventControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EventService service;

    @Test
    void addEventShouldReturnCreated() throws Exception
    {
        EventRequest request = new EventRequest();
        request.setName("Test Concert");
        request.setCategory("Concert");
        request.setDescription("Test event");
        request.setVenue("Main Stadium");
        request.setEventDate(LocalDate.now().plusDays(10));
        request.setEventTime(LocalTime.of(19, 0));
        request.setTotalSeats(100);

        EventResponse response = EventResponse.builder()
                .id(1L)
                .name("Test Concert")
                .category("Concert")
                .description("Test event")
                .venue("Main Stadium")
                .eventDate(request.getEventDate())
                .eventTime(request.getEventTime())
                .totalSeats(100)
                .availableSeats(100)
                .build();

        when(service.saveEvent(any(EventRequest.class))).thenReturn(response);

        mockMvc.perform(post("/event/add")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
}
