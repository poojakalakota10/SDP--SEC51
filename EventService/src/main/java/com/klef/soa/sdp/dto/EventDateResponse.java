package com.klef.soa.sdp.dto;

import java.time.LocalTime;

public class EventDateResponse
{
    private String eventName;
    private LocalTime eventTime;

    public EventDateResponse(String eventName, LocalTime eventTime)
    {
        this.eventName = eventName;
        this.eventTime = eventTime;
    }

    public String getEventName()
    {
        return eventName;
    }

    public LocalTime getEventTime()
    {
        return eventTime;
    }
}