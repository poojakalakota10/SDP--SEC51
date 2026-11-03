package com.klef.soa.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse 
{
    private Long id;
    private Long userId;
    private Long eventId;
    private Integer seatCount;
    private Double totalAmount;
}