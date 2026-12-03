package com.freelance.model;

import com.freelance.exception.InvalidInputException;

public class HourlyProject extends Project {
    private static final long serialVersionUID = 1L;

    private double hourlyRate;
    private double hoursWorked;

    public HourlyProject(String projectId, String title, String clientId, String status,
                         double hourlyRate, double hoursWorked) throws InvalidInputException {
        super(projectId, title, clientId, status);
        setHourlyRate(hourlyRate);
        setHoursWorked(hoursWorked);
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) throws InvalidInputException {
        if (hourlyRate <= 0) {
            throw new InvalidInputException("Hourly rate must be greater than 0.");
        }
        this.hourlyRate = hourlyRate;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(double hoursWorked) throws InvalidInputException {
        if (hoursWorked < 0) {
            throw new InvalidInputException("Hours worked cannot be negative.");
        }
        this.hoursWorked = hoursWorked;
    }

    @Override
    public String getProjectType() {
        return "Hourly";
    }

    @Override
    public double calculateInvoiceAmount() {
        return hourlyRate * hoursWorked;
    }

    @Override
    public String getBillingDetails() {
        return String.format("%.1f hrs @ $%.2f/hr", hoursWorked, hourlyRate);
    }
}
