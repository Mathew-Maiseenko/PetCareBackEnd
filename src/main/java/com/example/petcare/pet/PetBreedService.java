package com.example.petcare.pet;

import com.example.petcare.entity.PetBreed;
import com.example.petcare.pet.dto.PetBreedResponse;
import com.example.petcare.repository.PetBreedRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PetBreedService {
    private final PetBreedRepository petBreedRepository;

    @Transactional(readOnly = true)
    public List<PetBreedResponse> getBreeds(String query) {
        List<PetBreed> breeds;
        if (query == null || query.isBlank()) {
            breeds = petBreedRepository.findAll();
        } else {
            breeds = petBreedRepository.findByNameContainingIgnoreCase(query.trim());
        }
        return breeds.stream().map(PetBreedResponse::from).collect(Collectors.toList());
    }
}