package com.klef.soa.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.soa.sdp.dto.EventResponse;

@FeignClient(name = "EventService")
public interface EventClient
{
    @GetMapping("/event/display/{id}")
    EventResponse getEventById(@PathVariable Long id);
}
