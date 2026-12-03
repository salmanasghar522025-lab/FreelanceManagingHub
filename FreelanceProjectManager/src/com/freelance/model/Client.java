package com.freelance.model;

import com.freelance.exception.InvalidInputException;
import com.freelance.util.InputValidator;

public class Client extends Person {
    private static final long serialVersionUID = 1L;

    private String companyName;

    public Client(String id, String name, String companyName, String email, String phone) throws InvalidInputException {
        super(id, name, email, phone);
        setCompanyName(companyName);
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) throws InvalidInputException {
        this.companyName = InputValidator.requireNonEmpty(companyName, "Company Name");
    }

    @Override
    public String getRoleDescription() {
        return "Client (" + companyName + ")";
    }

    @Override
    public boolean matchesQuery(String query) {
        if (super.matchesQuery(query)) {
            return true;
        }
        return companyName.toLowerCase().contains(query.trim().toLowerCase());
    }
}
