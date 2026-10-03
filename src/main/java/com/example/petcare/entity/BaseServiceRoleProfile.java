package com.example.petcare.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MappedSuperclass;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class BaseServiceRoleProfile {

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    private String city;

    @Builder.Default
    @Column(name = "experience_years", nullable = false)
    private int experienceYears = 0;

    @Builder.Default
    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "reviews_count", nullable = false)
    private int reviewsCount = 0;

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "service_role_profile_services", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "service_name")
    private List<String> services = new ArrayList<>();
}
