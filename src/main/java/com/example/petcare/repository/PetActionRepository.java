package com.example.petcare.repository;

import com.example.petcare.entity.PetAction;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PetActionRepository extends JpaRepository<PetAction, UUID> {}