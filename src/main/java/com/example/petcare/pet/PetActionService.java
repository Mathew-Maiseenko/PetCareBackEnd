package com.example.petcare.pet;

import com.example.petcare.entity.PetAction;
import com.example.petcare.pet.dto.PetActionsResponse;
import com.example.petcare.repository.PetActionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PetActionService {
    private final PetActionRepository petActionRepository;

    @Transactional(readOnly = true)
    public PetActionsResponse getAvailableActions() {
        List<PetAction> actions = petActionRepository.findAll();
        return PetActionsResponse.from(actions);
    }
}