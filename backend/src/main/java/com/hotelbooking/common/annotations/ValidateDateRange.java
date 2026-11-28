package com.hotelbooking.common.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.hotelbooking.common.annotations.impl.DateRangeValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = DateRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidateDateRange {
    String message() default "Check-out must be at least 1 day after check-in";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
