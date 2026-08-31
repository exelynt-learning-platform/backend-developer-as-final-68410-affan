package com.example.booking.config;

import com.example.booking.entity.AppUser;
import com.example.booking.entity.Resource;
import com.example.booking.entity.Role;
import com.example.booking.repository.ResourceRepository;
import com.example.booking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(
            UserRepository userRepository,
            ResourceRepository resourceRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.findByUsername("admin").isEmpty()) {

                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setRole(Role.ADMIN);

                userRepository.save(admin);
            }


            if (userRepository.findByUsername("user").isEmpty()) {          //User seed

                AppUser user = new AppUser();
                user.setUsername("user");
                user.setPassword(passwordEncoder.encode("User@123"));
                user.setRole(Role.USER);

                userRepository.save(user);
            }


            if (resourceRepository.count() == 0) {                //seed resource

                Resource room = new Resource();
                room.setName("Conference Room A");
                room.setDescription("10-person meeting room");
                room.setPrice(new BigDecimal("1500.00"));
                room.setAvailable(true);

                resourceRepository.save(room);

                Resource suv = new Resource();
                suv.setName("Company SUV");
                suv.setDescription("Bookable company vehicle");
                suv.setPrice(new BigDecimal("3000.00"));
                suv.setAvailable(true);

                resourceRepository.save(suv);
            }
        };
    }
}