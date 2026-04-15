package com.campolead.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "producers")
@Getter
@Setter
public class Producer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(length = 64)
    private String phone;

    @Column(length = 320)
    private String email;

    @Column(length = 200)
    private String city;

    @Column(name = "state_uf", length = 4)
    private String stateUf;

    @Column(name = "farm_name", length = 500)
    private String farmName;

    @Column(length = 64)
    private String document;

    @Column(name = "client_type", length = 100)
    private String clientType;

    @Column(name = "preferred_time", length = 200)
    private String preferredTime;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_channels", columnDefinition = "jsonb")
    private List<String> preferredChannels = new ArrayList<>();

    @Column(length = 200)
    private String region;

    @Column(length = 20)
    private String cep;

    @Column(name = "address_note", columnDefinition = "TEXT")
    private String addressNote;

    @Column(name = "travel_time", length = 200)
    private String travelTime;

    @Column(name = "logistics_note", columnDefinition = "TEXT")
    private String logisticsNote;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "main_crops", columnDefinition = "jsonb")
    private List<String> mainCrops = new ArrayList<>();

    @Column(name = "area_ha")
    private Double areaHa;

    @Column(name = "potential_size", length = 200)
    private String potentialSize;

    @Column(name = "buying_window", length = 200)
    private String buyingWindow;

    @Column(name = "technical_notes", columnDefinition = "TEXT")
    private String technicalNotes;

    @Column(name = "priority_level", length = 20)
    private String priorityLevel;

    @Column(name = "commercial_status", length = 50)
    private String commercialStatus;

    @Column(name = "potential_range", length = 200)
    private String potentialRange;

    @Column(name = "payment_profile", length = 200)
    private String paymentProfile;

    @Column(length = 500)
    private String competitors;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "interested_products", columnDefinition = "jsonb")
    private List<String> interestedProducts = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> notes = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> tags = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }
}
