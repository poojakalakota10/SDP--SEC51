package com.klef.ms.service;

import java.util.List;

import com.klef.ms.dto.EventRequest;
import com.klef.ms.dto.EventResponse;

public interface EventService
{
    EventResponse saveEvent(EventRequest request);

    List<EventResponse> getAllEvents();

    EventResponse getEventById(Long id);

    EventResponse updateEvent(Long id, EventRequest request);

    void deleteEvent(Long id);
}
