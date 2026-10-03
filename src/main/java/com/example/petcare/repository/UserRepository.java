package com.example.petcare.repository;

import com.example.petcare.entity.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByTelephone(String telephone);

    boolean existsByTelephone(String telephone);
}
