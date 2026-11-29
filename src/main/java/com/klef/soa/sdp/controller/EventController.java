package com.klef.soa.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.soa.sdp.dto.EventDateResponse;
import com.klef.soa.sdp.dto.EventRequest;
import com.klef.soa.sdp.dto.EventResponse;
import com.klef.soa.sdp.service.EventService;

import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@Validated
@RequestMapping("/event")
public class EventController
{
    @Autowired
    private EventService service;

    @Value("${server.port}")
    private String port;

    @GetMapping("/")
    public String home()
    {
        return "Event Service Project";
    }

    @GetMapping("/instance")
    public String instance()
    {
        return "Event Service instance running on port: " + port;
    }

    @PostMapping("/add")
    public ResponseEntity<EventResponse> saveEvent(@Valid @RequestBody EventRequest request)
    {
        return new ResponseEntity<>(service.saveEvent(request), HttpStatus.CREATED);
    }

    @GetMapping("displayall")
    public ResponseEntity<List<EventResponse>> getAllEvents()
    {
        System.out.println("Event Service instance running on port: " + port);
        return ResponseEntity.ok(service.getAllEvents());
    }

    @GetMapping("display/{id}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable Long id)
    {
        return ResponseEntity.ok(service.getEventById(id));
    }

    @PutMapping("update/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request)
    {
        return ResponseEntity.ok(service.updateEvent(id, request));
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id)
    {
        service.deleteEvent(id);
        return ResponseEntity.ok("Event deleted successfully.");
    }
    
    @GetMapping("/search{date}")
    public ResponseEntity<?> getEventsByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date)
    {
        List<EventDateResponse> events = service.getEventsByDate(date);

        if (events.isEmpty())
        {
            return ResponseEntity.ok(
                "No event slots are available on " + date
            );
        }

        return ResponseEntity.ok(events);
    }
    
    @GetMapping("/search/date-range")
    public ResponseEntity<?> getEventsBetweenDates(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate) {

        if (fromDate.isAfter(toDate)) {
            return ResponseEntity.badRequest()
                    .body("From date cannot be after To date.");
        }

        List<EventDateResponse> events =
                service.getEventsBetweenDates(fromDate, toDate);

        if (events.isEmpty()) {
            return ResponseEntity.ok("No events available in this date range.");
        }

        return ResponseEntity.ok(events);
    }
    
    @GetMapping("/search/{venue}")
    public ResponseEntity<?> getEventsByvenue(
            @RequestParam String venue)
    {
        List<EventDateResponse> events = service.getEventsByLocation(venue);

        if (events.isEmpty())
        {
            return ResponseEntity.ok("No events available at this location.");
        }

        return ResponseEntity.ok(events);
    }
    
}
