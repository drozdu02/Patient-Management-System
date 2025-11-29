package com.patient_management_system.pms.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Gender {
    MALE,
    FEMALE;

    @JsonCreator
    public static Gender fromString(String gender) {
        return Gender.valueOf(gender.toUpperCase());
    }

    @JsonValue
    public String getGender() {
        return name();
    }

}
