package com.klef.soa.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.soa.sdp.entity.Role;
import com.klef.soa.sdp.entity.User;
import com.klef.soa.sdp.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
public class UserRepositoryTest
{
    @Autowired
    private UserRepository repository;


   
    // TEST CASE 1 : FIND ALL USERS
   

    @Test
    void testFindAllUsers()
    {
        List<User> users = repository.findAll();

        assertNotNull(users);

        System.out.println(
                "Total Users: " + users.size()
        );
    }


    
    // TEST CASE 2 : FIND USER BY ID
   

    @Test
    void testFindUserById()
    {
        Optional<User> user =
                repository.findById(12L);

        assertTrue(user.isPresent());

        assertEquals(
                12L,
                user.get().getId()
        );

        System.out.println(
                "User ID: " + user.get().getId()
        );

        System.out.println(
                "Email: " + user.get().getEmail()
        );
    }


    // =========================================================
    // TEST CASE 3 : FIND USER BY EMAIL
    // =========================================================

    @Test
    void testFindUserByEmail()
    {
        Optional<User> user =
                repository.findByEmail("admin@gmail.com");

        assertTrue(user.isPresent());

        assertEquals(
                "admin@gmail.com",
                user.get().getEmail()
        );

        System.out.println(
                "Email: " + user.get().getEmail()
        );

        System.out.println(
                "Role: " + user.get().getRole()
        );
    }


    // =========================================================
    // TEST CASE 4 : INVALID EMAIL
    // =========================================================

    @Test
    void testFindUserByInvalidEmail()
    {
        Optional<User> user =
                repository.findByEmail("notfound@gmail.com");

        // User should NOT exist
        assertFalse(user.isPresent());

        System.out.println(
                "Invalid email test passed"
        );
    }


  
    // TEST CASE 5 : DATABASE CONNECTION
 

    @Test
    void testDatabaseConnection()
    {
        long count = repository.count();

        assertTrue(count >= 0);

        System.out.println(
                "Total Users in Database: " + count
        );
    }


    // =========================================================
    // TEST CASE 6 : USER DETAILS
    // =========================================================

    @Test
    void testUserDetails()
    {
        Optional<User> user =
                repository.findById(12L);

        assertTrue(user.isPresent());

        User foundUser =
                user.get();

        assertNotNull(foundUser.getName());
        assertNotNull(foundUser.getEmail());
        assertNotNull(foundUser.getPassword());
        assertNotNull(foundUser.getContact());
        assertNotNull(foundUser.getRole());

        System.out.println(
                "Name: " + foundUser.getName()
        );

        System.out.println(
                "Email: " + foundUser.getEmail()
        );

        System.out.println(
                "Role: " + foundUser.getRole()
        );
    }


    
    // TEST CASE 7 : USER ROLE
    

    @Test
    void testUserRole()
    {
        Optional<User> user =
                repository.findById(12L);

        assertTrue(user.isPresent());

        assertEquals(
                Role.ADMIN,
                user.get().getRole()
        );

        System.out.println(
                "Role: " + user.get().getRole()
        );
    }



}