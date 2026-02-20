package com.drivz.bookingService.controllers;

import com.drivz.bookingService.dtos.*;
import com.drivz.bookingService.services.BookingService;
import com.drivz.bookingService.services.PaymentAsyncService;
import com.drivz.bookingService.services.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/booking")
public class BookingController {
    private final BookingService bookingService;
    private final PaymentAsyncService paymentAsyncServiceClient;

    public BookingController(BookingService bookingService, PaymentService paymentController, PaymentAsyncService paymentAsyncServiceClient) {
        this.bookingService = bookingService;
        this.paymentAsyncServiceClient = paymentAsyncServiceClient;
        
    }

    @PostMapping
    public ResponseEntity<CreateBookingResponseDto> createBooking(@RequestBody CreateBookingRequestDto createBookingDto){
        
        CreateBookingResponseDto response = bookingService.createBooking(createBookingDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/test")
    public ResponseEntity<?> testApi(){
        System.out.println("testing api called... inside Booking service");
        return new ResponseEntity<>(new String("this is from booking service"),HttpStatus.OK);
    }
    
    // Todo: This Api only for updating booking after driver assigned
    @PostMapping("/{bookingId}")
    public ResponseEntity<UpdateBookingResponseDto> updateBooking(@PathVariable("bookingId") long bookingId, 
                                                                  @RequestBody UpdateBookingRequestDto requestDto ){
        System.out.println(bookingId);
        System.out.println(requestDto.toString());
        return new ResponseEntity<>(bookingService.updateBooking(requestDto,bookingId),HttpStatus.OK);
    }
    
    @PostMapping("/start-ride")
    public ResponseEntity<Boolean> startRide(@RequestBody StartRideSocketRequestDto startRideSocketRequestDto){
       boolean response =  bookingService.startRide(startRideSocketRequestDto);
       
       return ResponseEntity.ok().body(response);
    }
    
        // internal checking driver arrived 
        @PostMapping("/internal/cab-arrived")
        public ResponseEntity<Boolean> checkCabArrived(@RequestBody CabArrivedCheckDto cabArrivedCheckDto){
            boolean arrived = bookingService.checkAndMarkCabArrived(cabArrivedCheckDto);
            
            return ResponseEntity.ok(arrived);
        }
        
    @PostMapping("/{bookingId}/end-ride")
    public ResponseEntity<RideCompletedResponseDto> endRide(@PathVariable Long bookingId, @RequestBody EndRideRequestDto dto){
        RideCompletedResponseDto completedResponse = bookingService.endRide(bookingId,dto);

        // todo: Ideally here other payment service to call by booking-- but here called directly paymentService
        InitPaymentRequestDto initPaymentRequest = new InitPaymentRequestDto(
                bookingId,completedResponse.getFare());
        paymentAsyncServiceClient.initPaymentAsync(initPaymentRequest);
        
        return ResponseEntity.ok(completedResponse);
    }
    
    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<RideCancelledResponse> cancelRide(@PathVariable Long bookingId, @PathVariable CancelRideRequestDto dto){
        
        RideCancelledResponse cancelRideResponse = bookingService.cancelRide(bookingId, dto);
        
        return ResponseEntity.ok(cancelRideResponse);
    }
}
