package com.example.petcare.pet;

import com.example.petcare.pet.dto.PetCharacteristicResponse;
import com.example.petcare.repository.PetCharacteristicRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PetCharacteristicService {
    private final PetCharacteristicRepository petCharacteristicRepository;

    @Transactional(readOnly = true)
    public List<PetCharacteristicResponse> getAllCharacteristics() {
        return petCharacteristicRepository.findAll().stream()
                .map(PetCharacteristicResponse::from).collect(Collectors.toList());
    }
}