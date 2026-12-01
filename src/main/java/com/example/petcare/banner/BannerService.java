package com.example.petcare.banner;

import com.example.petcare.banner.dto.BannerResponse;
import com.example.petcare.entity.Banner;
import com.example.petcare.repository.BannerRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerService {
    private final BannerRepository bannerRepository;
    @Transactional(readOnly = true)
    public List<BannerResponse> getActiveBanners() {
        List<BannerResponse> result = new ArrayList<>();
        List<Banner> allBanners = bannerRepository.findAll();
        for (Banner banner : allBanners) {
            if (banner.isActive()) {
                BannerResponse dto = new BannerResponse(banner.getId(), banner.getImageUrl());
                result.add(dto);
            }
        }
        return result;
    }

}
