package com.drivz.bookingService.services;

import com.drivz.bookingService.dtos.InitPaymentRequestDto;
import com.drivz.bookingService.dtos.PaymentResponseDto;
import com.drivz.bookingService.dtos.SelectPaymentModeRequestDto;
import com.drivz.bookingService.repositories.BookingRepository;
import com.drivz.bookingService.repositories.PaymentRepository;
import com.drivz.commonLibrary.models.Booking;
import com.drivz.commonLibrary.models.Payment;
import com.drivz.commonLibrary.models.PaymentMode;
import com.drivz.commonLibrary.models.PaymentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.drivz.bookingService.util.GenerateMockQr.generateUpiQr;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public PaymentResponseDto initPayment(InitPaymentRequestDto requestDto) {
        Optional<Payment> existing = paymentRepository.findByBookingId(requestDto.getBookingId());

        if (existing.isPresent()) {
            return toResponse(existing.get());
        }
        Booking booking = bookingRepository.findById(requestDto.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not exist"));
        Payment payment = new Payment().builder()
                .booking(booking)
                .paymentStatus(PaymentStatus.PENDING)
//                .paymentMode()
                .amount(requestDto.getAmount())
                .build();

        paymentRepository.save(payment);
        
        return toResponse(payment);
    }


    @Transactional
    @Override
    public PaymentResponseDto selectPaymentMode(
            Long bookingId, SelectPaymentModeRequestDto dto
    ) {

        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // guard 1: payment must be pending
        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException("Payment already processed");
        }

        // guard 2: passenger only
        if (!payment.getBooking().getPassenger().getId().equals(dto.getPassengerId())) {
            throw new RuntimeException("Only passenger can select payment mode");
        }

        // guard 3: mode already locked
        if (payment.getPaymentMode() != null) {
            return toResponse(payment); // idempotent
        }

        payment.setPaymentMode(dto.getPaymentMode());

        // generate QR only for UPI
        if (dto.getPaymentMode() == PaymentMode.UPI) {
            String qr = generateUpiQr(payment);
//            payment.setQrPayload(qr);
        }

        paymentRepository.save(payment);
        return toResponse(payment);
    }

    private PaymentResponseDto toResponse(Payment payment) {
        return new PaymentResponseDto().builder()
                .bookingId(payment.getBooking().getId())
                .amount(payment.getAmount())
                .mode(payment.getPaymentMode())
                .status(payment.getPaymentStatus())
                .build();
    }
}
