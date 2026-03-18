package com.banking.user;

import com.banking.common.dto.UserDto;
import com.banking.user.entity.User;
import com.banking.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Loading dummy data for user-service...");
            List<User> users = Arrays.asList(
                User.builder()
                    .id(UUID.fromString("11111111-1111-1111-1111-111111111111"))
                    .username("john.doe")
                    .email("john.doe@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("John")
                    .lastName("Doe")
                    .phoneNumber("+1-555-0101")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(6))
                    .updatedAt(LocalDateTime.now().minusMonths(6))
                    .build(),
                User.builder()
                    .id(UUID.fromString("22222222-2222-2222-2222-222222222222"))
                    .username("jane.smith")
                    .email("jane.smith@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Jane")
                    .lastName("Smith")
                    .phoneNumber("+1-555-0102")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(5))
                    .updatedAt(LocalDateTime.now().minusMonths(5))
                    .build(),
                User.builder()
                    .id(UUID.fromString("33333333-3333-3333-3333-333333333333"))
                    .username("bob.wilson")
                    .email("bob.wilson@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Bob")
                    .lastName("Wilson")
                    .phoneNumber("+1-555-0103")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(4))
                    .updatedAt(LocalDateTime.now().minusMonths(4))
                    .build(),
                User.builder()
                    .id(UUID.fromString("44444444-4444-4444-4444-444444444444"))
                    .username("alice.johnson")
                    .email("alice.johnson@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Alice")
                    .lastName("Johnson")
                    .phoneNumber("+1-555-0104")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(3))
                    .updatedAt(LocalDateTime.now().minusMonths(3))
                    .build(),
                User.builder()
                    .id(UUID.fromString("55555555-5555-5555-5555-555555555555"))
                    .username("charlie.brown")
                    .email("charlie.brown@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Charlie")
                    .lastName("Brown")
                    .phoneNumber("+1-555-0105")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.INACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(2))
                    .updatedAt(LocalDateTime.now().minusWeeks(2))
                    .build(),
                User.builder()
                    .id(UUID.fromString("66666666-6666-6666-6666-666666666666"))
                    .username("diana.prince")
                    .email("diana.prince@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Diana")
                    .lastName("Prince")
                    .phoneNumber("+1-555-0106")
                    .role(UserDto.UserRole.ADMIN)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(12))
                    .updatedAt(LocalDateTime.now().minusMonths(12))
                    .build(),
                User.builder()
                    .id(UUID.fromString("77777777-7777-7777-7777-777777777777"))
                    .username("edward.norton")
                    .email("edward.norton@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Edward")
                    .lastName("Norton")
                    .phoneNumber("+1-555-0107")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.INACTIVE)
                    .createdAt(LocalDateTime.now().minusDays(5))
                    .updatedAt(LocalDateTime.now().minusDays(5))
                    .build(),
                User.builder()
                    .id(UUID.fromString("88888888-8888-8888-8888-888888888888"))
                    .username("fiona.gallagher")
                    .email("fiona.gallagher@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Fiona")
                    .lastName("Gallagher")
                    .phoneNumber("+1-555-0108")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(1))
                    .updatedAt(LocalDateTime.now().minusMonths(1))
                    .build(),
                User.builder()
                    .id(UUID.fromString("99999999-9999-9999-9999-999999999999"))
                    .username("george.martin")
                    .email("george.martin@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("George")
                    .lastName("Martin")
                    .phoneNumber("+1-555-0109")
                    .role(UserDto.UserRole.CUSTOMER)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusWeeks(3))
                    .updatedAt(LocalDateTime.now().minusWeeks(3))
                    .build(),
                User.builder()
                    .id(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
                    .username("hannah.montana")
                    .email("hannah.montana@banking.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Hannah")
                    .lastName("Montana")
                    .phoneNumber("+1-555-0110")
                    .role(UserDto.UserRole.ADMIN)
                    .status(UserDto.UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now().minusMonths(8))
                    .updatedAt(LocalDateTime.now().minusMonths(8))
                    .build()
            );
            
            userRepository.saveAll(users);
            log.info("Successfully loaded {} users", users.size());
        } else {
            log.info("Users already exist in database, skipping data load");
        }
    }
}
