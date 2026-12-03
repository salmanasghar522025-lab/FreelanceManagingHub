package com.freelance.model;

import com.freelance.exception.InvalidInputException;
import com.freelance.service.Searchable;
import com.freelance.util.InputValidator;
import java.io.Serializable;

public abstract class Person implements Serializable, Searchable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String email;
    private String phone;

    public Person(String id, String name, String email, String phone) throws InvalidInputException {
        this.id = InputValidator.requireNonEmpty(id, "ID");
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidInputException {
        this.name = InputValidator.requireNonEmpty(name, "Name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidInputException {
        this.email = InputValidator.validateEmail(email);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) throws InvalidInputException {
        this.phone = InputValidator.validatePhone(phone);
    }

    public abstract String getRoleDescription();

    @Override
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return id.toLowerCase().contains(q)
                || name.toLowerCase().contains(q)
                || email.toLowerCase().contains(q)
                || phone.toLowerCase().contains(q);
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
