package com.example.petcare.config;

import com.example.petcare.entity.*;
import com.example.petcare.entity.enums.BookingStatus;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final BannerRepository bannerRepository;
    private final MasterEventRepository eventRepository;
    private final ReviewsRepository reviewsRepository;
    private final PetActionRepository petActionRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        initPetActions();
        createOwner();
        createNurse();
        createHotel();
        createServiceReviewDemoFlow();
        createBanners();
        createEvents();
        createReviews();
        User nurse = userRepository.findByTelephone("375291765432").orElseThrow();
        User hotel = userRepository.findByTelephone("375291234567").orElseThrow();
        updateMasterRating(nurse);
        updateMasterRating(hotel);
    }

    private void initPetActions() {
        if (petActionRepository.count() == 0) {
            List<PetAction> actions = List.of(
                    PetAction.builder().title("связаться с хозяином питомца").build(),
                    PetAction.builder().title("доставить в вет клинику").build(),
                    PetAction.builder().title("вызвать ветврача на дом").build(),
                    PetAction.builder().title("дать лекарство").build(),
                    PetAction.builder().title("решить самостоятельно").build()
            );
            petActionRepository.saveAll(actions);
        }
    }

    private void createOwner() {
        User user = User.builder()
                .telephone("375291234501")
                .name("Andrei")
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
                .telephone("375291765432")
                .name("Илья")
                .avatar("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcThLG7WmnGP3rJg9UYcWCSS1_QlzMEJOukxJubMz8BQzg&s=10")
                .password(passwordEncoder.encode("Test1234!"))
                .role(UserRole.ZOO_NURSE)
                .build();

        ZooNurse nurse = ZooNurse.builder()
                .user(user)
                .experienceYears(2)
                .price(BigDecimal.valueOf(15))
                .hasEducation(true)
                .description("Забочусь о питомцах, выгул и кормление по режиму.")
                .city("Минск")
                .rating(BigDecimal.ZERO)
                .reviewsCount(0)
                .services(List.of("Выгул", "Кормление", "Ночёвка"))
                .build();
        user.setNurseProfile(nurse);
        userRepository.save(user);
    }

    private void createHotel() {
        User user = User.builder()
                .telephone("375291234567")
                .password(passwordEncoder.encode("Test1234!"))
                .role(UserRole.ZOO_HOTEL)
                .build();

        ZooHotel hotel = ZooHotel.builder()
                .user(user)
                .hotelName("Лапки Отель")
                .address("г. Минск, ул. Примерная, 10")
                .worksByContract(true)
                .price(BigDecimal.valueOf(20))
                .description("Передержка с заботой и ежедневными прогулками.")
                .city("Минск")
                .rating(BigDecimal.ZERO)
                .reviewsCount(0)
                .services(List.of("Передержка", "Прогулка"))
                .build();
        user.setHotelProfile(hotel);
        userRepository.save(user);
    }

    private void createServiceReviewDemoFlow() {
        String password = passwordEncoder.encode("Test1234!");

        User ownerUser = User.builder()
                .telephone("375331122334")
                .name("Анна")
                .avatar("https://i.pravatar.cc/150?img=9")
                .password(password)
                .role(UserRole.PET_OWNER)
                .build();

        PetOwner owner = PetOwner.builder().user(ownerUser).build();
        Pet pet = Pet.builder()
                .owner(owner)
                .petType("Собака")
                .breed("Шпиц")
                .age(2)
                .hasVaccination(true)
                .build();
        owner.getPets().add(pet);
        ownerUser.setOwnerProfile(owner);
        userRepository.save(ownerUser);

        User nurseUser = User.builder()
                .telephone("375441122335")
                .name("Елена")
                .avatar("https://i.pravatar.cc/150?img=25")
                .password(password)
                .role(UserRole.ZOO_NURSE)
                .build();

        ZooNurse nurse = ZooNurse.builder()
                .user(nurseUser)
                .experienceYears(3)
                .price(BigDecimal.valueOf(18))
                .hasEducation(true)
                .description("Забочусь о питомцах, выгул и кормление по режиму.")
                .city("Минск")
                .rating(BigDecimal.ZERO)
                .reviewsCount(0)
                .services(List.of("Выгул", "Кормление", "Ночёвка"))
                .build();
        nurseUser.setNurseProfile(nurse);
        userRepository.save(nurseUser);

        Booking booking = Booking.builder()
                .master(nurseUser)
                .owner(owner)
                .pet(pet)
                .nurse(nurse)
                .date(LocalDate.parse("2026-12-23"))
                .allDay(false)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .status(BookingStatus.COMPLETED)
                .totalPrice(BigDecimal.valueOf(36))
                .reviewDismissed(false)
                .build();
        bookingRepository.save(booking);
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
        User nurse = userRepository.findByTelephone("375291765432").orElseThrow();
        MasterEvent event1 = new MasterEvent();
        event1.setMaster(nurse);
        event1.setDate(LocalDate.parse("2026-12-28"));
        event1.setTitle("Выгул собаки");
        event1.setAllDay(false);
        event1.setStartTime(LocalTime.parse("10:00"));
        event1.setEndTime(LocalTime.parse("12:00"));
        eventRepository.save(event1);

        MasterEvent event2 = new MasterEvent();
        event2.setMaster(nurse);
        event2.setDate(LocalDate.parse("2026-12-24"));
        event2.setTitle("Кормление");
        event2.setAllDay(false);
        event2.setStartTime(LocalTime.parse("14:00"));
        event2.setEndTime(LocalTime.parse("15:00"));
        eventRepository.save(event2);
    }

    private void createReviews() {
        if (reviewsRepository.count() > 0) {
            return;
        }
        User owner = userRepository.findByTelephone("375291234501").orElseThrow();
        User anna = userRepository.findByTelephone("375331122334").orElseThrow();
        User nurse = userRepository.findByTelephone("375291765432").orElseThrow();
        User hotel = userRepository.findByTelephone("375291234567").orElseThrow();
        reviewsRepository.save(Reviews.builder().author(owner).master(nurse).rating(5).text("Отличный специалист!").build());
        reviewsRepository.save(Reviews.builder().author(owner).master(nurse).rating(5).text("Огромное спасибо за профессионализм и заботу! Зооняня грамотно выполняет свою работу. К животным отнсится очень хорошо. Очень рекомендую!").build());
        reviewsRepository.save(Reviews.builder().author(anna).master(nurse).rating(5).text("Хорошо погулял с собакой.").build());
        reviewsRepository.save(Reviews.builder().author(owner).master(hotel).rating(5).text("Лучшая передержка!").build());
        reviewsRepository.save(Reviews.builder().author(anna).master(hotel).rating(4).text("Всё понравилось.").build());
    }

    private void updateMasterRating(User master) {
        List<Reviews> allReviews = reviewsRepository.findAll();
        int sum = 0;
        int count = 0;
        for (Reviews review : allReviews) {
            if (review.getMaster() != null && review.getMaster().getId().equals(master.getId())) {
                sum += review.getRating();
                count++;
            }
        }
        if (count > 0) {
            BigDecimal newRating = BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(count), 1, RoundingMode.HALF_UP);
            if (master.getNurseProfile() != null) {
                master.getNurseProfile().setRating(newRating);
                master.getNurseProfile().setReviewsCount(count);
            }
            else if (master.getHotelProfile() != null) {
                master.getHotelProfile().setRating(newRating);
                master.getHotelProfile().setReviewsCount(count);
            }
            userRepository.save(master);
        }
    }
}
