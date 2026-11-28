package com.klef.soa.sdp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.soa.sdp.entity.User;


@Repository
public interface UserRepository extends JpaRepository<User, Long> 
{
	//from User where email=?1 and password=?2
   Optional<User> findByEmailAndPassword(String email, String password);
   Optional<User> findByEmail(String email);
    
}