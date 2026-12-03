package com.freelance.model;

import com.freelance.exception.InvalidInputException;
import com.freelance.service.Billable;
import com.freelance.service.Searchable;
import com.freelance.util.InputValidator;
import java.io.Serializable;
import java.time.LocalDate;

public abstract class Project implements Serializable, Billable, Searchable {
    private static final long serialVersionUID = 1L;

    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_PAID = "Paid";

    private final String projectId;
    private String title;
    private String clientId;
    private String status;
    private String createdDate;

    public Project(String projectId, String title, String clientId, String status) throws InvalidInputException {
        this.projectId = InputValidator.requireNonEmpty(projectId, "Project ID");
        setTitle(title);
        setClientId(clientId);
        setStatus(status);
        this.createdDate = LocalDate.now().toString();
    }

    public String getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) throws InvalidInputException {
        this.title = InputValidator.requireNonEmpty(title, "Project Title");
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) throws InvalidInputException {
        this.clientId = InputValidator.requireNonEmpty(clientId, "Client ID");
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) throws InvalidInputException {
        String clean = InputValidator.requireNonEmpty(status, "Status");
        if (!clean.equals(STATUS_IN_PROGRESS) && !clean.equals(STATUS_COMPLETED) && !clean.equals(STATUS_PAID)) {
            throw new InvalidInputException("Invalid status: " + clean);
        }
        this.status = clean;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void cycleStatus() {
        if (STATUS_IN_PROGRESS.equals(status)) {
            status = STATUS_COMPLETED;
        } else if (STATUS_COMPLETED.equals(status)) {
            status = STATUS_PAID;
        } else {
            status = STATUS_IN_PROGRESS;
        }
    }

    public abstract String getProjectType();
    public abstract String getBillingDetails();

    @Override
    public String generateInvoiceText() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            FREELANCE INVOICE           \n");
        sb.append("========================================\n");
        sb.append("Project ID   : ").append(projectId).append("\n");
        sb.append("Project Title: ").append(title).append("\n");
        sb.append("Client ID    : ").append(clientId).append("\n");
        sb.append("Project Type : ").append(getProjectType()).append("\n");
        sb.append("Created Date : ").append(createdDate).append("\n");
        sb.append("Status       : ").append(status).append("\n");
        sb.append("Billing Info : ").append(getBillingDetails()).append("\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL DUE    : $%.2f%n", calculateInvoiceAmount()));
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return projectId.toLowerCase().contains(q)
                || title.toLowerCase().contains(q)
                || clientId.toLowerCase().contains(q)
                || getProjectType().toLowerCase().contains(q)
                || status.toLowerCase().contains(q);
    }
}
