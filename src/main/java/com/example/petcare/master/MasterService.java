package com.example.petcare.master;

import com.example.petcare.entity.User;
import com.example.petcare.master.dto.MasterResponse;
import com.example.petcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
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
}
