package com.offerdesk.offer_desk.common;

import com.offerdesk.offer_desk.common.exception.BadRequestException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Canonical department catalog shared by student profiles, drives, and applications.
public enum Department {
    CSE("CSE"),
    IT("IT"),
    ECE("ECE"),
    EEE("EEE"),
    CIVIL("Civil"),
    MECH("Mech");

    public static final List<String> LABELS =
            Arrays.stream(values()).map(Department::label).toList();

    public static final String INVALID_MESSAGE =
            "Department must be CSE, IT, ECE, EEE, Civil, or Mech";

    private final String label;

    Department(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Optional<Department> parse(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String value = raw.trim();
        return Arrays.stream(values())
                .filter(department -> department.label.equalsIgnoreCase(value))
                .findFirst();
    }

    public static String canonical(String raw) {
        return parse(raw).orElseThrow(() -> new BadRequestException(INVALID_MESSAGE)).label;
    }
}
