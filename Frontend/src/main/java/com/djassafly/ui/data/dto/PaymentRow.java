package com.djassafly.ui.data.dto;

public record PaymentRow(String reference, String client, String mode,
                         String amount, String status, String date) {
}
