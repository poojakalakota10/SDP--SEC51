package com.klef.soa.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.soa.sdp.client.EventClient;
import com.klef.soa.sdp.client.UserClient;
import com.klef.soa.sdp.dto.BookingRequest;
import com.klef.soa.sdp.dto.BookingResponse;
import com.klef.soa.sdp.dto.EventResponse;
import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.entity.Booking;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.repository.BookingRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService
{
    @Autowired
    private BookingRepository repository;

    private final UserClient userClient;

    private final EventClient eventClient;

    private final HttpServletRequest httpServletRequest;


    @Override
    public BookingResponse saveBooking(BookingRequest request)
    {
        String authorization =
                httpServletRequest.getHeader("Authorization");

        System.out.println("AUTHORIZATION = " + authorization);

        UserResponse user =
                getUserFromUserService(
                        request.getUserId(),
                        authorization
                );

        EventResponse event =
                getEventFromEventService(
                        request.getEventId()
                );

        if (event.getAvailableSeats() == null)
        {
            throw new ResourceNotFoundException(
                    "Event seat availability is not available for event id : "
                    + request.getEventId()
            );
        }

        if (request.getSeatCount() > event.getAvailableSeats())
        {
            throw new IllegalArgumentException(
                    "Only " + event.getAvailableSeats()
                    + " seats are available for this event."
            );
        }

        Booking booking = Booking.builder()
                .userId(user.getId())
                .eventId(event.getId())
                .seatCount(request.getSeatCount())
                .totalAmount(
                        event.getPrice() * request.getSeatCount()
                )
                .status("CONFIRMED")
                .build();

        Booking savedBooking = repository.save(booking);

        return mapToResponse(savedBooking);
    }


    @Override
    public List<BookingResponse> getAllBookings()
    {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    @Override
    public BookingResponse getBookingById(Long id)
    {
        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id
                        )
                );

        return mapToResponse(booking);
    }


    @Override
    public BookingResponse updateBooking(
            Long id,
            BookingRequest request)
    {
        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id
                        )
                );

        String authorization =
                httpServletRequest.getHeader("Authorization");

        UserResponse user =
                getUserFromUserService(
                        request.getUserId(),
                        authorization
                );

        EventResponse event =
                getEventFromEventService(
                        request.getEventId()
                );

        if (event.getAvailableSeats() == null)
        {
            throw new ResourceNotFoundException(
                    "Event seat availability is not available for event id : "
                    + request.getEventId()
            );
        }

        if (request.getSeatCount() > event.getAvailableSeats())
        {
            throw new IllegalArgumentException(
                    "Only " + event.getAvailableSeats()
                    + " seats are available for this event."
            );
        }

        booking.setUserId(user.getId());
        booking.setEventId(event.getId());
        booking.setSeatCount(request.getSeatCount());
        booking.setTotalAmount(
                event.getPrice()
                * request.getSeatCount()
        );

        Booking updatedBooking =
                repository.save(booking);

        return mapToResponse(updatedBooking);
    }


    /*
     * USER SERVICE CIRCUIT BREAKER
     */

    @CircuitBreaker(
            name = "userService",
            fallbackMethod = "userServiceFallback"
    )
    public UserResponse getUserFromUserService(
            Long userId,
            String authorization)
    {
        return userClient.getUserById(
                userId,
                authorization
        );
    }


    public UserResponse userServiceFallback(
            Long userId,
            String authorization,
            Throwable throwable)
    {
        throw new RuntimeException(
                "User Service is currently unavailable. Please try again later."
        );
    }




    @CircuitBreaker(
            name = "eventService",
            fallbackMethod = "eventServiceFallback"
    )
    public EventResponse getEventFromEventService(
            Long eventId)
    {
        return eventClient.getEventById(eventId);
    }


    public EventResponse eventServiceFallback(
            Long eventId,
            Throwable throwable)
    {
        throw new RuntimeException(
                "Event Service is currently unavailable. Please try again later."
        );
    }


    @Override
    public void deleteBooking(Long id)
    {
        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id
                        )
                );

        repository.delete(booking);
    }


    @Override
    public List<BookingResponse> getBookingsByUserId(
            Long userId)
    {
        return repository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    @Override
    public BookingResponse cancelBooking(Long id)
    {
        Booking booking =
                repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id : " + id
                        )
                );

        booking.setStatus("CANCELLED");

        Booking cancelledBooking =
                repository.save(booking);

        return mapToResponse(cancelledBooking);
    }


    private BookingResponse mapToResponse(
            Booking booking)
    {
        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .eventId(booking.getEventId())
                .seatCount(booking.getSeatCount())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .build();
    }
}