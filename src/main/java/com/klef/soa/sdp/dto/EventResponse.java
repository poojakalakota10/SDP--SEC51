package com.klef.soa.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class EventResponse 
{
	    private Long id;
	    private String name;
	    private String category;
	    private Double price;
	    private Integer quantity;
}
