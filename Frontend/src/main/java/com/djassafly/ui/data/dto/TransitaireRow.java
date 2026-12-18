package com.djassafly.ui.data.dto;

public record TransitaireRow(String company, String manager, String email,
                             String phone, String warehouse, int parcels,
                             boolean active) {
}
