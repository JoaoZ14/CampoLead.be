package com.campolead.web.producers.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProducerRequest {

    private String name;
    private String phone;
    private String email;
    private String city;
    private String stateUf;
    private String farmName;
    private String document;
    private String clientType;
    private String preferredTime;
    private List<String> preferredChannels;
    private String region;
    private String cep;
    private String addressNote;
    private String travelTime;
    private String logisticsNote;
    private List<String> mainCrops;
    private Double areaHa;
    private String potentialSize;
    private String buyingWindow;
    private String technicalNotes;
    private String priorityLevel;
    private String commercialStatus;
    private String potentialRange;
    private String paymentProfile;
    private String competitors;
    private List<String> interestedProducts;
    private List<String> notes;
    private List<String> tags;

    public List<String> safeList(List<String> v) {
        return v == null ? new ArrayList<>() : new ArrayList<>(v);
    }
}
