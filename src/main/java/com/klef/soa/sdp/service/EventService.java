package com.klef.soa.sdp.service;

import java.time.LocalDate;
import java.util.List;

import com.klef.soa.sdp.dto.EventDateResponse;
import com.klef.soa.sdp.dto.EventRequest;
import com.klef.soa.sdp.dto.EventResponse;

public interface EventService
{
    EventResponse saveEvent(EventRequest request);

    List<EventResponse> getAllEvents();
    
    List<EventDateResponse> getEventsByDate(LocalDate date);

    EventResponse getEventById(Long id);

    EventResponse updateEvent(Long id, EventRequest request);
    
    List<EventDateResponse> getEventsBetweenDates(LocalDate fromDate, LocalDate toDate);

    List<EventDateResponse> getEventsByLocation(String venue);

    void deleteEvent(Long id);

}
