package com.drivz.socketServer.controller;

import com.drivz.commonLibrary.models.BookingStatus;
import com.drivz.socketServer.api.BookingServiceApi;
import com.drivz.socketServer.dtos.*;
import com.drivz.socketServer.helper.ApiCall;
import com.drivz.socketServer.helper.Helper;
import com.drivz.socketServer.producer.KafkaProducerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import reactor.core.publisher.Sinks;

@Slf4j
@RestController
@RequestMapping("/api/socket")
public class DriverRequestController {

    private final SimpMessagingTemplate simpMessagingTemplate;

    private final KafkaProducerService kafkaProducerService;
    private final Helper helper;
    private final ApiCall apiCall;
    private final BookingServiceApi bookingServiceApi;


    public DriverRequestController(SimpMessagingTemplate simpMessagingTemplate, RestTemplate restTemplate, KafkaProducerService kafkaProducerService, Helper helper, ApiCall apiCall, BookingServiceApi bookingServiceApi) {
        this.simpMessagingTemplate = simpMessagingTemplate;
        this.kafkaProducerService = kafkaProducerService;
        this.helper = helper;
        this.apiCall = apiCall;
        this.bookingServiceApi = bookingServiceApi;
    }

    @GetMapping
    public Boolean help() {
        System.out.println("before publish the message to topic");
        kafkaProducerService.publishMessage("sample-topic", "Hello");
        System.out.println("after publish the message to topic");
        return true;
    }


    @PostMapping("/newRide")
    public ResponseEntity<Boolean> raiseRideRequest(@RequestBody RideRequestDto requestDto) {
        sendDriversNewRideRequest(requestDto);
        return new ResponseEntity<>(Boolean.TRUE, HttpStatus.OK);
    }

    public void sendDriversNewRideRequest(RideRequestDto rideRequestDto) {
//        return "Periodic message from server " + System.currentTimeMillis(); 

        // TODO: Ideally the request should only go to nearby drivers, but for simplicity we sent it every driver
        simpMessagingTemplate.convertAndSend("/topic/rideRequest", rideRequestDto);
    }


    // Todo: This API called when drive accept ride
    // making synchronize for only call one driver at a time  ---  
    @MessageMapping("/rideResponse/{userId}")
    public synchronized void rideResponseHandler(@DestinationVariable("userId") String userId,
                                                 RideResponseDto responseDto) {
        // simply call update api for updating booking details
        UpdateBookingRequestDto requestDto = UpdateBookingRequestDto.builder()
                .status(BookingStatus.SCHEDULED)
                .driverId(Long.parseLong(userId))
                .otp(helper.generateOtp())
                .build();
        System.out.println(responseDto.getBookingId());

        ResponseEntity<UpdateBookingRequestDto> response = apiCall.callBookingUpdateApi(requestDto, responseDto.getBookingId());

        System.out.println(response);
    }


    // driver location streaming via web-socket
    @MessageMapping("/driver/location")
    public void handleDriverLocation(DriverLocationDto driverLocationDto) {
        // push driver location to passenger
        simpMessagingTemplate.convertAndSend(
                "/topic/ride/" +
                        driverLocationDto.getBookingId() +
                        "/location", driverLocationDto);

        // Persist location every 30 second
        if (helper.shouldPersist(driverLocationDto.getBookingId())) {
            boolean resultSaveInDB = helper.persistDriverLocation(driverLocationDto);
            System.out.println("driver location saved status : " + resultSaveInDB);
        }


        // Check cab arrival
        boolean arrived = helper.checkCabArrived(driverLocationDto);

        // if arrived broadcast to passenger that subscribe this booking status
        if (arrived) {
            simpMessagingTemplate
                    .convertAndSend(
                            "/topic/ride" +
                                    driverLocationDto.getBookingId() +
                                    "/status",
                            "CAB_ARRIVED"
                    );
        }

    }


    // Ride start via web-socket 
    @MessageMapping("/ride/start")
    public void startRideViaSocket(StartRideSocketRequestDto dto) {

        // call  booking service for OTP validation + status update
        boolean response = apiCall.callBookingStartRide(dto);

        // check if response success -> notify passenger
        if (response) {
            RideStatusUpdateDto updateDto = RideStatusUpdateDto.builder()
                    .bookingId(dto.getBookingId())
                    .status(BookingStatus.IN_RIDE)
                    .build();
            // send to passenger UI
            simpMessagingTemplate.convertAndSend(
                    "/topic/ride/" + dto.getBookingId() + "/status",
                    updateDto
            );

        }
    }

    // Ride end via web-socket 
    @MessageMapping("/ride/{bookingId}/end")
    public void endRideViaSocket(@DestinationVariable Long bookingId, EndRideRequestDto endRideRequestDto) {
        // call booking service for end ride
        RideCompletedResponseDto rideCompletedResponse = bookingServiceApi.endRide(bookingId, endRideRequestDto);


        // Broadcast completion to subscribers (passenger + driver)
        simpMessagingTemplate.convertAndSend(
                "/topic/ride/" + bookingId + "/completed",
                rideCompletedResponse
        );
        
    }

    
    
    

    //  // Ride cancel via web-socket 
    @MessageMapping("/ride/{bookingId}/cancel")
    public void cancelRide(@DestinationVariable Long bookingId, CancelRideRequestDto cancelDto) {
        // call booking service for cancel ride
        RideCancelledResponse cancelRideResponse = bookingServiceApi.cancelRide(bookingId, cancelDto);

        simpMessagingTemplate.convertAndSend(
                "/topic/ride/" + bookingId + "/status",
                cancelRideResponse
        );
    }
//    One-line interview explanation
//    “Cancellation is a state transition, completion is a terminal domain event, so they’re broadcasted on different topics.”
    
    
    
}

    