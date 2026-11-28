package com.klef.soa.sdp.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;

import com.klef.soa.sdp.dto.LoginRequest;
import com.klef.soa.sdp.dto.BookingResponse;
import com.klef.soa.sdp.dto.EventResponse;
import com.klef.soa.sdp.dto.UserRequest;
import com.klef.soa.sdp.dto.UserResponse;

public interface UserService 
{

    UserResponse saveUser(UserRequest request); //registration

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UserRequest request);

    void deleteUser(Long id);
    
    //implementation form EventService Project
    List<EventResponse> displayAllEvents();
    
    //implementation from BookingService Project
    List<BookingResponse> displayBookingsbyUserId(Long userid);
    
    UserResponse userLogin(LoginRequest request);
    
    UserDetails loadUserByUsername(String username);

}