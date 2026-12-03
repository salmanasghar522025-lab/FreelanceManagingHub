package com.freelance.model;

import com.freelance.exception.InvalidInputException;
import com.freelance.util.InputValidator;

public class Freelancer extends Person {
    private static final long serialVersionUID = 1L;

    private String specialty;

    public Freelancer(String id, String name, String email, String phone, String specialty) throws InvalidInputException {
        super(id, name, email, phone);
        setSpecialty(specialty);
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) throws InvalidInputException {
        this.specialty = InputValidator.requireNonEmpty(specialty, "Specialty");
    }

    @Override
    public String getRoleDescription() {
        return "Freelancer - " + specialty;
    }
}
