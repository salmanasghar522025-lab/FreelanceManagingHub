package com.freelance.model;

import com.freelance.exception.InvalidInputException;

public class FixedPriceProject extends Project {
    private static final long serialVersionUID = 1L;

    private double fixedFee;
    private double discount;

    public FixedPriceProject(String projectId, String title, String clientId, String status,
                             double fixedFee, double discount) throws InvalidInputException {
        super(projectId, title, clientId, status);
        setFixedFee(fixedFee);
        setDiscount(discount);
    }

    public double getFixedFee() {
        return fixedFee;
    }

    public void setFixedFee(double fixedFee) throws InvalidInputException {
        if (fixedFee <= 0) {
            throw new InvalidInputException("Fixed fee must be greater than 0.");
        }
        this.fixedFee = fixedFee;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) throws InvalidInputException {
        if (discount < 0 || discount >= fixedFee) {
            throw new InvalidInputException("Discount must be >= 0 and less than the fixed fee.");
        }
        this.discount = discount;
    }

    @Override
    public String getProjectType() {
        return "Fixed-Price";
    }

    @Override
    public double calculateInvoiceAmount() {
        return fixedFee - discount;
    }

    @Override
    public String getBillingDetails() {
        if (discount > 0) {
            return String.format("$%.2f base (-$%.2f discount)", fixedFee, discount);
        }
        return String.format("$%.2f flat fee", fixedFee);
    }
}
