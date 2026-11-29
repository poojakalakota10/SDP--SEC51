package com.klef.soa.sdp.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klef.soa.sdp.client.BookingClient;
import com.klef.soa.sdp.client.EventClient;
import com.klef.soa.sdp.dto.LoginRequest;
import com.klef.soa.sdp.dto.BookingResponse;
import com.klef.soa.sdp.dto.EventResponse;
import com.klef.soa.sdp.dto.UserRequest;
import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.entity.Role;
import com.klef.soa.sdp.entity.User;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.exception.UnauthorizedException;
import com.klef.soa.sdp.repository.UserRepository;
import com.klef.soa.sdp.security.JwtUtil;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService 
{
  @Autowired
  private UserRepository repository;
  private final EventClient eventClient;
  private final BookingClient bookingClient;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;

    @Override
    public UserResponse saveUser(UserRequest request) 
    	{
            Role userRole;

            try {
                userRole = Role.valueOf(request.getRole().trim().toUpperCase());
            } catch (Exception e) {
                throw new IllegalArgumentException("Role must be one of ADMIN, MANAGER, USER");
            }
            
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .contact(request.getContact())
                .role(userRole)
                .build();

        User savedUser = repository.save(user);

        return mapToResponse(savedUser);
    }

    @Override
    public List<UserResponse> getAllUsers() 
    {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse) // this - userobject -- converted into response
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) 
    {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id : " + id));

        return mapToResponse(user);
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest request) 
    {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id : " + id));
        Role userRole;
        
        try {
            userRole = Role.valueOf(request.getRole().trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Role must be one of ADMIN, MANAGER, USER");
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setContact(request.getContact());
        user.setRole(userRole);

        User updatedUser = repository.save(user);

        return mapToResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {

        User user = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id : " + id));

        repository.delete(user);
    }
    private UserResponse mapToResponse(User user) 
    {
        return mapToResponse(user, null);
    }
    

    private UserResponse mapToResponse(User user,String token) 
    {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .contact(user.getContact())
                .role(user.getRole().name())
                .token(token)
                .build();
    }

  @Override
  @CircuitBreaker(
		  name="EventService",
		  fallbackMethod="EventServiceFallback"
		  )
 
  public List<EventResponse> displayAllEvents() 
  {
	  List<EventResponse> events= eventClient.getAllEvents();
	  
	  System.out.println("Event data recieved successfully:");
	  System.out.println(events);
      return events;
    
  }
  
  public List<EventResponse> EventServiceFallback(Throwable throwable)
  {
	  System.out.println("================");
	  System.out.println("Event Service is unavailable");
	  System.out.println("Circuit Breaker Fallback executed.");
	  System.out.println("================");
	  return Collections.emptyList();
	  
  }

  @Override
  public List<BookingResponse> displayBookingsbyUserId(Long userid) {
	// TODO Auto-generated method stub
	  return bookingClient.displayBookingsByUserId(userid);
	  }

  @Override
  public UserResponse userLogin(LoginRequest request) 
	{
      User user = repository.findByEmail(request.getEmail())
              .filter(foundUser -> passwordEncoder.matches(
                      request.getPassword(),
                      foundUser.getPassword()))
              .orElseThrow(() ->
                      new UnauthorizedException(
                              "Invalid Email or Password"));

      UserDetails userDetails = loadUserByUsername(user.getEmail());
      String token = jwtUtil.generateToken(userDetails);

      return mapToResponse(user, token);
  }
  
  @Override
	public UserDetails loadUserByUsername(String username)
	{
          User user = repository.findByEmail(username)
	            .orElseThrow(() ->
	                    new UsernameNotFoundException(
	                            "User not found with email: " + username));

	    return org.springframework.security.core.userdetails.User
	            .withUsername(user.getEmail())
	            .password(user.getPassword())
	            .authorities(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
	            .build();
	}
}