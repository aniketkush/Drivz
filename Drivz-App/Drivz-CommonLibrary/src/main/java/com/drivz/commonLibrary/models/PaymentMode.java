package com.drivz.commonLibrary.models;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



public enum PaymentMode {
    CASH,
    UPI
}