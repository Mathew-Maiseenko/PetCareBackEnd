package com.example.petcare.entity;

import com.example.petcare.entity.enums.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "pet_type", nullable = false)
    private String petType;

    @Column(nullable = false)
    private String breed;

    @Column(nullable = false)
    private int age;

    @Column(name = "has_vaccination", nullable = false)
    private boolean hasVaccination;

    private String name;

    private String avatar;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @Column(name = "is_sterilized", nullable = false)
    private boolean isSterilized = false;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private PetOwner owner;

    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "pet_characteristics",
            joinColumns = @JoinColumn(name = "pet_id"),
            inverseJoinColumns = @JoinColumn(name = "characteristic_id")
    )
    private List<PetCharacteristic> characteristics = new ArrayList<>();

    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "pet_emergency_actions",
            joinColumns = @JoinColumn(name = "pet_id"),
            inverseJoinColumns = @JoinColumn(name = "action_id")
    )
    private List<PetAction> emergencyActions = new ArrayList<>();
}
