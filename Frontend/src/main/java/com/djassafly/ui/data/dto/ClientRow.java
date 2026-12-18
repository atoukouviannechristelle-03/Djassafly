package com.djassafly.ui.data.dto;

public record ClientRow(String name, String email, String phone,
                        int orders, String registeredAt) {
}
