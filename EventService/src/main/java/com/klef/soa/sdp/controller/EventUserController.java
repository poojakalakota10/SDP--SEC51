package com.klef.soa.sdp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.soa.sdp.client.UserClient;
import com.klef.soa.sdp.dto.UserResponse;

@RestController
@RequestMapping("/event")
public class EventUserController
{
    @Autowired
    private UserClient userClient;

    @GetMapping("/user/{id}")
    public ResponseEntity<UserResponse> getUserFromUserService(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization)
    {
        return ResponseEntity.ok(userClient.getUserById(id, authorization));
    }
}
