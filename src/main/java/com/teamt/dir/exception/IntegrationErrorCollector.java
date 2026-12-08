package com.teamt.dir.exception;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.ArrayList;
import java.util.List;

@Component
@RequestScope
public class IntegrationErrorCollector {
    private final List<IntegrationError> errors = new ArrayList<>();

    public void add(IntegrationError error) {
        errors.add(error);
    }

    public List<IntegrationError> getAll() {
        return List.copyOf(errors);
    }

    public void clear() {
        errors.clear();
    }
}