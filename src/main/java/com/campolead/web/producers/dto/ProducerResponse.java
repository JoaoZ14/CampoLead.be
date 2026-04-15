package com.campolead.web.producers.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProducerResponse {
    String id;
    String name;
    String phone;
    String email;
    String city;
    String stateUf;
    String farmName;
    String document;
    String clientType;
    String preferredTime;
    List<String> preferredChannels;
    String region;
    String cep;
    String addressNote;
    String travelTime;
    String logisticsNote;
    List<String> mainCrops;
    Double areaHa;
    String potentialSize;
    String buyingWindow;
    String technicalNotes;
    String priorityLevel;
    String commercialStatus;
    String potentialRange;
    String paymentProfile;
    String competitors;
    List<String> interestedProducts;
    List<String> notes;
    List<String> tags;
    String createdAt;
    String updatedAt;
}
