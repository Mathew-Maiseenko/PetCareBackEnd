package com.example.petcare.config;

import com.example.petcare.entity.*;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.repository.BannerRepository;
import com.example.petcare.repository.MasterEventRepository;
import com.example.petcare.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BannerRepository bannerRepository;
    private final MasterEventRepository eventRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        createOwner();
        createNurse();
        createHotel();
        createBanners();
        createEvents();
    }

    private void createOwner() {
        User user = User.builder()
                .telephone("79991234567")
                .country("Россия")
                .name("Test1234!")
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
                .name("Mathew")
                .password(passwordEncoder.encode("Test1234!"))
                .role(UserRole.ZOO_NURSE)
                .build();

        ZooNurse nurse = ZooNurse.builder()
                .user(user)
                .experienceYears(2)
                .price(BigDecimal.valueOf(1500))
                .hasEducation(true)
                .description("Забочусь о питомцах, выгул и кормление по режиму.")
                .city("Москва")
                .rating(BigDecimal.valueOf(4.8))
                .reviewsCount(12)
                .services(List.of("Выгул", "Кормление", "Ночёвка"))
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
                .description("Передержка с заботой и ежедневными прогулками.")
                .city("Минск")
                .rating(BigDecimal.valueOf(4.5))
                .reviewsCount(8)
                .build();
        user.setHotelProfile(hotel);
        userRepository.save(user);
    }

    private void createBanners() {
        if (bannerRepository.count() == 0) {
            bannerRepository.save(Banner.builder()
                    .imageUrl("banner2.jpg")
                    .isActive(true)
                    .build());
            bannerRepository.save(Banner.builder()
                    .imageUrl("banner.jpg")
                    .isActive(true)
                    .build());
            bannerRepository.save(Banner.builder()
                    .imageUrl("banner3.jpg")
                    .isActive(true)
                    .build());
        }
    }

    private void createEvents() {
        if (eventRepository.count() > 0) {
            return;
        }
        User nurse = userRepository.findByTelephone("79997654321").orElseThrow();
        MasterEvent event1 = new MasterEvent();
        event1.setMaster(nurse);
        event1.setDate(LocalDate.parse("2026-12-15"));
        event1.setTitle("Выгул собаки");
        event1.setAllDay(false);
        event1.setStartTime(LocalTime.parse("10:00"));
        event1.setEndTime(LocalTime.parse("12:00"));
        eventRepository.save(event1);

        MasterEvent event2 = new MasterEvent();
        event2.setMaster(nurse);
        event2.setDate(LocalDate.parse("2026-12-17"));
        event2.setTitle("Кормление");
        event2.setAllDay(false);
        event2.setStartTime(LocalTime.parse("14:00"));
        event2.setEndTime(LocalTime.parse("15:00"));
        eventRepository.save(event2);
    }
}
