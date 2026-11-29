package com.klef.soa.sdp.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookingResponse
{
    private Long id;
    private Long userId;
    private Long eventId;
    private Integer seatCount;
    private Double totalAmount;
    private String status;
}
