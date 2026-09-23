package com.klef.soa.sdp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.soa.sdp.dto.EventRequest;
import com.klef.soa.sdp.dto.EventResponse;
import com.klef.soa.sdp.entity.Event;
import com.klef.soa.sdp.repository.EventRepository;
import com.klef.soa.sdp.service.EventServiceImpl;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest
{
    @Mock
    private EventRepository repository;

    @InjectMocks
    private EventServiceImpl service;

    private EventRequest request;

    @BeforeEach
    void setUp()
    {
        request = new EventRequest();
        request.setName("Test Concert");
        request.setCategory("Concert");
        request.setDescription("Test event");
        request.setVenue("Main Stadium");
        request.setEventDate(LocalDate.now().plusDays(10));
        request.setEventTime(LocalTime.of(19, 0));
        request.setTotalSeats(100);
    }

    @Test
    void saveEventShouldSetAvailableSeatsEqualToTotalSeats()
    {
        Event saved = Event.builder()
                .id(1L)
                .name(request.getName())
                .category(request.getCategory())
                .description(request.getDescription())
                .venue(request.getVenue())
                .eventDate(request.getEventDate())
                .eventTime(request.getEventTime())
                .totalSeats(100)
                .availableSeats(100)
                .build();

        when(repository.save(any(Event.class))).thenReturn(saved);

        EventResponse response = service.saveEvent(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(100, response.getAvailableSeats());
    }

    @Test
    void getEventByIdShouldReturnEvent()
    {
        Event event = Event.builder()
                .id(1L)
                .name("Test Concert")
                .category("Concert")
                .description("Test event")
                .venue("Main Stadium")
                .eventDate(LocalDate.now().plusDays(10))
                .eventTime(LocalTime.of(19, 0))
                .totalSeats(100)
                .availableSeats(80)
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(event));

        EventResponse response = service.getEventById(1L);

        assertEquals("Test Concert", response.getName());
        assertEquals(80, response.getAvailableSeats());
    }
}
