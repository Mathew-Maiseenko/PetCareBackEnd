package com.example.petcare.config;

import com.example.petcare.entity.Pet;
import com.example.petcare.entity.PetOwner;
import com.example.petcare.entity.User;
import com.example.petcare.entity.ZooHotel;
import com.example.petcare.entity.ZooNurse;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.repository.UserRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        createOwner();
        createNurse();
        createHotel();
    }

    private void createOwner() {
        User user = User.builder()
                .telephone("79991234567")
                .country("Россия")
                .name("Иван Тестов")
                .password(passwordEncoder.encode("Test1234!"))
                .role(UserRole.PET_OWNER)
                .build();

        PetOwner owner = PetOwner.builder().user(user).build();
        owner.getPets().add(Pet.builder()
                .owner(owner)
                .petType("Собака")
                .breed("Лабрадор")
                .age(3)
                .hasVaccination(true)
                .build());
        user.setOwnerProfile(owner);
        userRepository.save(user);
    }

    private void createNurse() {
        User user = User.builder()
                .telephone("79997654321")
                .country("Россия")
                .name("Мария Ситтер")
                .password(passwordEncoder.encode("Test1234!"))
                .role(UserRole.ZOO_NURSE)
                .build();

        ZooNurse nurse = ZooNurse.builder()
                .user(user)
                .experienceYears(2)
                .price(BigDecimal.valueOf(1500))
                .hasEducation(true)
                .build();
        user.setNurseProfile(nurse);
        userRepository.save(user);
    }

    private void createHotel() {
        User user = User.builder()
                .telephone("375291234567")
                .country("Беларусь")
                .password(passwordEncoder.encode("Test1234!"))
                .role(UserRole.ZOO_HOTEL)
                .build();

        ZooHotel hotel = ZooHotel.builder()
                .user(user)
                .hotelName("Лапки Отель")
                .address("г. Минск, ул. Примерная, 10")
                .worksByContract(true)
                .price(BigDecimal.valueOf(2000))
                .build();
        user.setHotelProfile(hotel);
        userRepository.save(user);
    }
}
