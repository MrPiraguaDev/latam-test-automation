package com.greensqa.generator.service;

import com.greensqa.common.model.Entity;

public interface IValidationService {

    record ValidationResult(boolean valid, String reason) {
        public static ValidationResult ok() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult fail(String reason) {
            return new ValidationResult(false, reason);
        }
    }

    ValidationResult validate(Entity entity);
}
