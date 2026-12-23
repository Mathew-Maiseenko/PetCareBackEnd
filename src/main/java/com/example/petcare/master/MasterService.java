package com.example.petcare.master;

import com.example.petcare.entity.BlockedUser;
import com.example.petcare.entity.MasterEvent;
import com.example.petcare.entity.User;
import com.example.petcare.master.dto.MasterDetailsResponse;
import com.example.petcare.master.dto.MasterResponse;
import com.example.petcare.master.dto.MasterSearchResponse;
import com.example.petcare.repository.BlockedUserRepository;
import com.example.petcare.repository.MasterEventRepository;
import com.example.petcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MasterService {
    private final UserRepository userRepository;
    private final MasterEventRepository eventRepository;
    private final BlockedUserRepository blockedUserRepository;
    @Transactional(readOnly = true)
    public List<MasterResponse> getRecommendedMasters(UUID userId) {
        List<MasterResponse> result = new ArrayList<>();
        List<User> allUsers = userRepository.findAll();
        List<BlockedUser> allBlocked = blockedUserRepository.findAll();
        for (User user : allUsers) {
            boolean isBlocked = false;
            for (BlockedUser blockedUser : allBlocked) {
                if (blockedUser.getBlocker() != null && blockedUser.getBlocker().getId().equals(userId) && blockedUser.getBlocked() != null && blockedUser.getBlocked().getId().equals(user.getId())) {
                    isBlocked = true;
                    break;
                }
            }
            if (isBlocked) {
                continue;
            }
            if (user.getNurseProfile() != null) {
                BigDecimal rating = user.getNurseProfile().getRating();
                if (rating != null && rating.compareTo(BigDecimal.valueOf(4.5)) >= 0) {
                    result.add(new MasterResponse(user.getId(), user.getName(), user.getAvatar(), user.getRole(), rating));
                }
            }
            else if (user.getHotelProfile() != null) {
                BigDecimal rating = user.getHotelProfile().getRating();
                if (rating != null && rating.compareTo(BigDecimal.valueOf(4.5)) >= 0) {
                    result.add(new MasterResponse(user.getId(), user.getHotelProfile().getHotelName(), user.getAvatar(), user.getRole(), rating));
                }
            }
        }
        result.sort(Comparator.comparing(MasterResponse::getRating).reversed());
        return result;
    }

    public List<MasterSearchResponse> searchMasters(UUID userId, String query, String role, Integer priceFrom, Integer priceTo, Integer experienceFrom, Integer experienceTo, Boolean education, Boolean contract, String date, String sort, String city) {
        List<MasterSearchResponse> result = new ArrayList<>();
        List<User> allUsers = userRepository.findAll();
        List<BlockedUser> allBlocked = blockedUserRepository.findAll();
        for (User user : allUsers) {
            boolean isBlocked = false;
            for (BlockedUser blockedUser : allBlocked) {
                if (blockedUser.getBlocker() != null && blockedUser.getBlocker().getId().equals(userId) && blockedUser.getBlocked() != null && blockedUser.getBlocked().getId().equals(user.getId())) {
                    isBlocked = true;
                    break;
                }
            }
            if (isBlocked) {
                continue;
            }
            if (role != null && !user.getRole().getJsonValue().equals(role)) {
                continue;
            }
            BigDecimal price = null;
            Integer exp = null;
            Boolean hasEdu = null;
            BigDecimal rating = BigDecimal.ZERO;
            Boolean worksByContract = null;
            if (user.getNurseProfile() != null) {
                price = user.getNurseProfile().getPrice();
                exp = user.getNurseProfile().getExperienceYears();
                hasEdu = user.getNurseProfile().isHasEducation();
                rating = user.getNurseProfile().getRating();
            }
            else if (user.getHotelProfile() != null) {
                price = user.getHotelProfile().getPrice();
                rating = user.getHotelProfile().getRating();
                worksByContract = user.getHotelProfile().isWorksByContract();
            }
            else {
                continue;
            }

            String name = user.getName();
            if (user.getHotelProfile() != null) {
                name = user.getHotelProfile().getHotelName();
            }

            String roleText = "";
            if (user.getNurseProfile() != null) {
                roleText = "зооняня";
            }
            else if (user.getHotelProfile() != null) {
                roleText = "зоогостиница";
            }

            if (query != null && !query.isEmpty()) {
                String lowerQuery = query.toLowerCase();
                String lowerName = "";
                if (name != null) {
                    lowerName = name.toLowerCase();
                }
                boolean matchesName = lowerName.contains(lowerQuery);
                boolean matchesRole = roleText.contains(lowerQuery);
                if (!matchesName && !matchesRole) {
                    continue;
                }
            }

            if (priceFrom != null && price != null && price.intValue() < priceFrom) {
                continue;
            }
            if (priceTo != null && price != null && price.intValue() > priceTo) {
                continue;
            }

            if (experienceFrom != null && exp != null && exp < experienceFrom) {
                continue;
            }
            if (experienceTo != null && exp != null && exp > experienceTo) {
                continue;
            }

            if (education != null && hasEdu != null && !hasEdu.equals(education)) {
                continue;
            }

            if (contract != null) {
                if (worksByContract == null) {
                    continue;
                }
                if (!worksByContract.equals(contract)) {
                    continue;
                }
            }

            if (city != null && !city.isEmpty()) {
                String[] cities = city.split(",");
                boolean cityMatches = false;
                String masterCity = null;
                if (user.getNurseProfile() != null) {
                    masterCity = user.getNurseProfile().getCity();
                }
                else if (user.getHotelProfile() != null) {
                    masterCity = user.getHotelProfile().getCity();
                }
                if (masterCity != null) {
                    for (String c : cities) {
                        if (masterCity.contains(c.trim())) {
                            cityMatches = true;
                            break;
                        }
                    }
                }
                if (!cityMatches) {
                    continue;
                }
            }

            if (date != null && !date.isEmpty()) {
                List<MasterEvent> masterEvents = eventRepository.findAll();
                boolean isBusy = false;
                for (MasterEvent event : masterEvents) {
                    if (event.getMaster().getId().equals(user.getId())
                            && event.getDate().toString().equals(date)) {
                        isBusy = true;
                        break;
                    }
                }
                if (isBusy) {
                    continue;
                }
            }
            result.add(new MasterSearchResponse(user.getId(), name, user.getAvatar(), user.getRole(), rating, price));
        }
        if ("popular".equals(sort)) {
            result.sort(Comparator.comparing(MasterSearchResponse::getRating).reversed().thenComparing(MasterSearchResponse::getPrice));
        }
        else {
            result.sort(Comparator.comparing(MasterSearchResponse::getRating).reversed());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public MasterDetailsResponse getMasterDetails(UUID masterId) {
        User user = userRepository.findById(masterId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Master not found"));
        String name = user.getName();
        String description = null;
        BigDecimal rating = BigDecimal.ZERO;
        Integer reviewsCount = 0;
        BigDecimal price = null;
        String city = null;
        List<String> services = null;
        if (user.getNurseProfile() != null) {
            name = user.getName();
            description = user.getNurseProfile().getDescription();
            rating = user.getNurseProfile().getRating();
            reviewsCount = user.getNurseProfile().getReviewsCount();
            price = user.getNurseProfile().getPrice();
            city = user.getNurseProfile().getCity();
            if (user.getNurseProfile().getServices() != null) {
                services = new ArrayList<>(user.getNurseProfile().getServices());
            }
        }
        else if (user.getHotelProfile() != null) {
            name = user.getHotelProfile().getHotelName();
            description = user.getHotelProfile().getDescription();
            rating = user.getHotelProfile().getRating();
            reviewsCount = user.getHotelProfile().getReviewsCount();
            price = user.getHotelProfile().getPrice();
            city = user.getHotelProfile().getCity();
            if (user.getHotelProfile().getServices() != null) {
                services = new ArrayList<>(user.getHotelProfile().getServices());
            }
        }
        else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a master");
        }
        return new MasterDetailsResponse(user.getId(), name, user.getAvatar(), user.getRole(), description, rating, reviewsCount, price, city, user.getTelephone(), services);
    }
}
