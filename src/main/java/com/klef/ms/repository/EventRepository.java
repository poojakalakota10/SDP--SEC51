package com.klef.ms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.entity.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>
{
}
