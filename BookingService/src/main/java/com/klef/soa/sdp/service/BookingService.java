package com.klef.soa.sdp.service;

import java.util.List;

import com.klef.soa.sdp.dto.BookingRequest;
import com.klef.soa.sdp.dto.BookingResponse;

public interface BookingService
{
    BookingResponse saveBooking(BookingRequest request);

    List<BookingResponse> getAllBookings();

    BookingResponse getBookingById(Long id);

    BookingResponse updateBooking(Long id, BookingRequest request);

    void deleteBooking(Long id);

    List<BookingResponse> getBookingsByUserId(Long userId);

    BookingResponse cancelBooking(Long id);
}
