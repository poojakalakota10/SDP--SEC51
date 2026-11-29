package com.klef.soa.sdp.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.soa.sdp.dto.EventDateResponse;
import com.klef.soa.sdp.dto.EventRequest;
import com.klef.soa.sdp.dto.EventResponse;
import com.klef.soa.sdp.entity.Event;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.repository.EventRepository;

@Service
public class EventServiceImpl implements EventService
{
    @Autowired
    private EventRepository repository;

    @Override
    public EventResponse saveEvent(EventRequest request)
    {
        Event event = Event.builder()
                .name(request.getName())
                .category(request.getCategory())
                .description(request.getDescription())
                .venue(request.getVenue())
                .eventDate(request.getEventDate())
                .eventTime(request.getEventTime())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getTotalSeats())
                .price(request.getPrice())
                .build();

        Event savedEvent = repository.save(event);

        return mapToResponse(savedEvent);
    }

    @Override
    public List<EventResponse> getAllEvents()
    {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public EventResponse getEventById(Long id)
    {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));

        return mapToResponse(event);
    }

    @Override
    public EventResponse updateEvent(Long id, EventRequest request)
    {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));

        int seatsAlreadySold = event.getTotalSeats() - event.getAvailableSeats();

        if (request.getTotalSeats() < seatsAlreadySold)
        {
            throw new IllegalArgumentException(
                    "Total seats cannot be less than seats already sold: " + seatsAlreadySold);
        }

        event.setName(request.getName());
        event.setCategory(request.getCategory());
        event.setDescription(request.getDescription());
        event.setVenue(request.getVenue());
        event.setEventDate(request.getEventDate());
        event.setEventTime(request.getEventTime());
        event.setTotalSeats(request.getTotalSeats());
        event.setAvailableSeats(request.getTotalSeats() - seatsAlreadySold);
        event.setPrice(request.getPrice());

        Event updatedEvent = repository.save(event);

        return mapToResponse(updatedEvent);
    }

    @Override
    public void deleteEvent(Long id)
    {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));

        repository.delete(event);
    }

    private EventResponse mapToResponse(Event event)
    {
        return EventResponse.builder()
                .id(event.getId())
                .name(event.getName())
                .category(event.getCategory())
                .description(event.getDescription())
                .venue(event.getVenue())
                .eventDate(event.getEventDate())
                .eventTime(event.getEventTime())
                .totalSeats(event.getTotalSeats())
                .availableSeats(event.getAvailableSeats())
                .price(event.getPrice())
                .build();
    }
    
    @Override
    public List<EventDateResponse> getEventsByDate(LocalDate date)
    {
        List<Event> events = repository.findByEventDate(date);

        return events.stream()
                .map(event -> new EventDateResponse(
                        event.getName(),
                        event.getEventDate(),
                        event.getEventTime(),
                        event.getVenue()
                ))
                .toList();
    }
    
    @Override
    public List<EventDateResponse> getEventsBetweenDates(
            LocalDate fromDate, LocalDate toDate)
    {
        List<Event> events =
                repository.findByEventDateBetween(fromDate, toDate);

        return events.stream()
                .map(event -> new EventDateResponse(
                        event.getName(),
                        event.getEventDate(),
                        event.getEventTime(),
                        event.getVenue()
                ))
                .toList();
    }

    @Override
    public List<EventDateResponse> getEventsByLocation(String venue)
    {
        List<Event> events = repository.findByVenueIgnoreCase(venue);

        return events.stream()
                .map(event -> new EventDateResponse(
                        event.getName(),
                        event.getEventDate(),
                        event.getEventTime(),
                        event.getVenue()
                ))
                .toList();
    }
}
