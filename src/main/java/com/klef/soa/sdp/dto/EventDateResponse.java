
package com.klef.soa.sdp.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class EventDateResponse {

    private String eventName;
    private LocalDate eventDate;
    private LocalTime eventTime;
    private String venue;

    public EventDateResponse(String eventName, LocalDate eventDate,
                             LocalTime eventTime, String venue) {
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.venue = venue;
    }

    public String getEventName() {
        return eventName;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public LocalTime getEventTime() {
        return eventTime;
    }

    public String getVenue() {
        return venue;
    }
}
