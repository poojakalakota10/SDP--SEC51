package com.klef.soa.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.klef.soa.sdp.dto.EventResponse;

@FeignClient(name="EventService")
public interface EventClient 
{
	@GetMapping("event/displayall")
	List<EventResponse> getAllEvents();

}
