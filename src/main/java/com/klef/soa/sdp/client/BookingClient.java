package com.klef.soa.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.soa.sdp.dto.BookingResponse;

@FeignClient(name = "BookingService")
public interface BookingClient
{
    @GetMapping("/booking/displaybyuser")
    List<BookingResponse> displayBookingsByUserId(
            @RequestParam("userId") Long userId);
}