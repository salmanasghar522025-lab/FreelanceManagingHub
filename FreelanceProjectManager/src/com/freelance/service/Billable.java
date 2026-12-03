package com.freelance.service;

public interface Billable {
    double calculateInvoiceAmount();
    String generateInvoiceText();
}
