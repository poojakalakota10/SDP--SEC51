package com.klef.soa.sdp.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventResponse
{
    private Long id;
    private String name;
    private String category;
    private String description;
    private String venue;
    private LocalDate eventDate;
    private LocalTime eventTime;
    private Integer totalSeats;
    private Integer availableSeats;
    private Double price;
}