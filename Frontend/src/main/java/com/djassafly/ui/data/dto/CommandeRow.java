package com.djassafly.ui.data.dto;

public record CommandeRow(String number, String client, String source,
                          String article, String price, String total,
                          String transitaire, String status) {
}
