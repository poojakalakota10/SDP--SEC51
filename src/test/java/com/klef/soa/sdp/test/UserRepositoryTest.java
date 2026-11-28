package com.klef.soa.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.soa.sdp.entity.Role;
import com.klef.soa.sdp.entity.User;
import com.klef.soa.sdp.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    private User createTestUser() {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        User user = User.builder()
                .name("JUnit User")
                .email("junit" + unique + "@gmail.com")
                .password("encoded-test-password")
                .contact("9" + unique + "123")
                .role(Role.USER)
                .build();

        return repository.save(user);
    }

    @Test
    void testFindAllUsers() {
        createTestUser();

        List<User> users = repository.findAll();

        assertNotNull(users);
        assertFalse(users.isEmpty());
        System.out.println("Total Users: " + users.size());
    }

    @Test
    void testFindUserById() {
        User savedUser = createTestUser();

        Optional<User> user = repository.findById(savedUser.getId());

        assertTrue(user.isPresent());
        assertEquals(savedUser.getId(), user.get().getId());
        System.out.println("User ID: " + user.get().getId());
        System.out.println("Email: " + user.get().getEmail());
    }

    @Test
    void testFindUserByEmail() {
        User savedUser = createTestUser();

        Optional<User> user = repository.findByEmail(savedUser.getEmail());

        assertTrue(user.isPresent());
        assertEquals(savedUser.getEmail(), user.get().getEmail());
        System.out.println("Email: " + user.get().getEmail());
        System.out.println("Role: " + user.get().getRole());
    }

    @Test
    void testFindUserByInvalidEmail() {
        Optional<User> user = repository.findByEmail("notfound-" + UUID.randomUUID() + "@gmail.com");

        assertFalse(user.isPresent());
    }

    @Test
    void testDatabaseConnection() {
        long count = repository.count();

        assertTrue(count >= 0);
        System.out.println("Total Users in Database: " + count);
    }

    @Test
    void testUserDetails() {
        User savedUser = createTestUser();

        Optional<User> user = repository.findById(savedUser.getId());

        assertTrue(user.isPresent());

        User foundUser = user.get();

        assertNotNull(foundUser.getName());
        assertNotNull(foundUser.getEmail());
        assertNotNull(foundUser.getPassword());
        assertNotNull(foundUser.getContact());
        assertNotNull(foundUser.getRole());

        System.out.println("Name: " + foundUser.getName());
        System.out.println("Email: " + foundUser.getEmail());
        System.out.println("Role: " + foundUser.getRole());
    }

    @Test
    void testUserRole() {
        User savedUser = createTestUser();

        Optional<User> user = repository.findById(savedUser.getId());

        assertTrue(user.isPresent());
        assertEquals("USER", user.get().getRole().name());
        System.out.println("Role: " + user.get().getRole().name());
    }

    @Test
    void testTotalUserCount() {
        long countBefore = repository.count();

        createTestUser();

        long countAfter = repository.count();

        assertEquals(countBefore + 1, countAfter);
    }

    @Test
    void testUserRoleFilter() {
        User savedUser = createTestUser();

        Optional<User> foundUser = repository.findByEmail(savedUser.getEmail());

        assertTrue(foundUser.isPresent());
        assertEquals(Role.USER, foundUser.get().getRole());
    }
}
