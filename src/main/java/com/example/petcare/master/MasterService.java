package com.example.petcare.master;

import com.example.petcare.entity.User;
import com.example.petcare.master.dto.MasterResponse;
import com.example.petcare.master.dto.MasterSearchResponse;
import com.example.petcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterService {
    private final UserRepository userRepository;
    @Transactional(readOnly = true)
    public List<MasterResponse> getRecommendedMasters() {
        List<MasterResponse> result = new ArrayList<>();
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            if (user.getNurseProfile() != null) {
                BigDecimal rating = user.getNurseProfile().getRating();
                result.add(new MasterResponse(user.getId(), user.getName(), user.getAvatar(), user.getRole(), rating));
            }
            else if (user.getHotelProfile() != null) {
                BigDecimal rating = user.getHotelProfile().getRating();
                result.add(new MasterResponse(user.getId(), user.getHotelProfile().getHotelName(), user.getAvatar(), user.getRole(), rating));
            }
        }
        return result;
    }

    public List<MasterSearchResponse> searchMasters(String query, String role, Integer priceFrom, Integer priceTo, Integer experienceFrom, Integer experienceTo, Boolean education, Boolean contract, String sort) {
        List<MasterSearchResponse> result = new ArrayList<>();
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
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

            result.add(new MasterSearchResponse(user.getId(), name, user.getAvatar(), user.getRole(), rating, price));
        }
        if ("price_asc".equals(sort)) {
            result.sort(Comparator.comparing(MasterSearchResponse::getPrice));
        }
        else if ("price_desc".equals(sort)) {
            result.sort(Comparator.comparing(MasterSearchResponse::getPrice).reversed());
        }
        else {
            result.sort(Comparator.comparing(MasterSearchResponse::getRating).reversed());
        }
        return result;
    }
}
