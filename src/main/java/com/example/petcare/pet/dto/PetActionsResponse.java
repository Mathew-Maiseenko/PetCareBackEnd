package com.example.petcare.pet.dto;

import com.example.petcare.entity.PetAction;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
public class PetActionsResponse {
    private List<ActionDto> actions;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ActionDto {
        private String id;
        private String title;

        public static ActionDto from(PetAction action) {
            ActionDto dto = new ActionDto();
            dto.setId(action.getId().toString());
            dto.setTitle(action.getTitle());
            return dto;
        }
    }

    public static PetActionsResponse from(List<PetAction> actions) {
        PetActionsResponse response = new PetActionsResponse();
        response.setActions(actions.stream()
                .map(ActionDto::from)
                .collect(Collectors.toList()));
        return response;
    }
}