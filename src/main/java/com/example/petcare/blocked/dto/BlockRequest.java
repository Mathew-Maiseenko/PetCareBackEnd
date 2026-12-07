package com.example.petcare.blocked.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
public class BlockRequest {
    private UUID blockedId;
}
