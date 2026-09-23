package com.klef.soa.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse
{
    private Long id;
    private String name;
    private String category;
    private String venue;
    private Double price;
    private Integer availableSeats;
}
