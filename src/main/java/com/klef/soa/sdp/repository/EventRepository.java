package com.klef.soa.sdp.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.soa.sdp.entity.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>
{

	List<Event> findByEventDate(LocalDate date);
	
	List<Event> findByEventDateBetween(LocalDate fromDate, LocalDate toDate);

	List<Event> findByVenueIgnoreCase(String venue);
}
