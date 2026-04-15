package com.campolead.web.producers;

import com.campolead.domain.Producer;
import com.campolead.domain.Tenant;
import com.campolead.web.producers.dto.ProducerRequest;
import com.campolead.web.producers.dto.ProducerResponse;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ProducerMapper {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;

    private ProducerMapper() {}

    public static Producer newEntity(Tenant tenant, ProducerRequest r) {
        Producer p = new Producer();
        p.setTenant(tenant);
        apply(p, r);
        return p;
    }

    public static void apply(Producer p, ProducerRequest r) {
        if (r.getName() != null) {
            p.setName(r.getName().trim());
        }
        p.setPhone(blankToNull(r.getPhone()));
        p.setEmail(blankToNull(r.getEmail()));
        p.setCity(blankToNull(r.getCity()));
        p.setStateUf(upperOrNull(r.getStateUf()));
        p.setFarmName(blankToNull(r.getFarmName()));
        p.setDocument(blankToNull(r.getDocument()));
        p.setClientType(blankToNull(r.getClientType()));
        p.setPreferredTime(blankToNull(r.getPreferredTime()));
        p.setPreferredChannels(r.getPreferredChannels() == null ? new java.util.ArrayList<>() : r.safeList(r.getPreferredChannels()));
        p.setRegion(blankToNull(r.getRegion()));
        p.setCep(digitsOrNull(r.getCep()));
        p.setAddressNote(blankToNull(r.getAddressNote()));
        p.setTravelTime(blankToNull(r.getTravelTime()));
        p.setLogisticsNote(blankToNull(r.getLogisticsNote()));
        p.setMainCrops(r.getMainCrops() == null ? new java.util.ArrayList<>() : r.safeList(r.getMainCrops()));
        p.setAreaHa(r.getAreaHa());
        p.setPotentialSize(blankToNull(r.getPotentialSize()));
        p.setBuyingWindow(blankToNull(r.getBuyingWindow()));
        p.setTechnicalNotes(blankToNull(r.getTechnicalNotes()));
        p.setPriorityLevel(blankToNull(r.getPriorityLevel()));
        p.setCommercialStatus(blankToNull(r.getCommercialStatus()));
        p.setPotentialRange(blankToNull(r.getPotentialRange()));
        p.setPaymentProfile(blankToNull(r.getPaymentProfile()));
        p.setCompetitors(blankToNull(r.getCompetitors()));
        p.setInterestedProducts(
                r.getInterestedProducts() == null ? new java.util.ArrayList<>() : r.safeList(r.getInterestedProducts()));
        p.setNotes(r.getNotes() == null ? new java.util.ArrayList<>() : r.safeList(r.getNotes()));
        p.setTags(r.getTags() == null ? new java.util.ArrayList<>() : r.safeList(r.getTags()));
    }

    public static ProducerResponse toResponse(Producer p) {
        return ProducerResponse.builder()
                .id(p.getId().toString())
                .name(p.getName())
                .phone(p.getPhone())
                .email(p.getEmail())
                .city(p.getCity())
                .stateUf(p.getStateUf())
                .farmName(p.getFarmName())
                .document(p.getDocument())
                .clientType(p.getClientType())
                .preferredTime(p.getPreferredTime())
                .preferredChannels(copyList(p.getPreferredChannels()))
                .region(p.getRegion())
                .cep(p.getCep())
                .addressNote(p.getAddressNote())
                .travelTime(p.getTravelTime())
                .logisticsNote(p.getLogisticsNote())
                .mainCrops(copyList(p.getMainCrops()))
                .areaHa(p.getAreaHa())
                .potentialSize(p.getPotentialSize())
                .buyingWindow(p.getBuyingWindow())
                .technicalNotes(p.getTechnicalNotes())
                .priorityLevel(p.getPriorityLevel())
                .commercialStatus(p.getCommercialStatus())
                .potentialRange(p.getPotentialRange())
                .paymentProfile(p.getPaymentProfile())
                .competitors(p.getCompetitors())
                .interestedProducts(copyList(p.getInterestedProducts()))
                .notes(copyList(p.getNotes()))
                .tags(copyList(p.getTags()))
                .createdAt(fmt(p.getCreatedAt()))
                .updatedAt(fmt(p.getUpdatedAt()))
                .build();
    }

    private static java.util.List<String> copyList(java.util.List<String> l) {
        return l == null ? java.util.List.of() : java.util.List.copyOf(l);
    }

    private static String fmt(Instant i) {
        return i == null ? null : ISO.format(i);
    }

    private static String blankToNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }

    private static String upperOrNull(String s) {
        String t = blankToNull(s);
        return t == null ? null : t.toUpperCase(Locale.ROOT);
    }

    private static String digitsOrNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.replaceAll("\\D", "");
    }
}
