package com.drivz.bookingService.util;

import com.drivz.commonLibrary.models.Payment;

public class GenerateMockQr {
    public static String generateUpiQr(Payment payment) {
        return "upi://pay?pa=driver@upi&am=" + payment.getAmount();
    }
}
