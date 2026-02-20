package com.drivz.bookingService.services;

import com.drivz.bookingService.api.DrivzSocketApi;
import com.drivz.bookingService.api.LocationServiceApi;
import com.drivz.bookingService.controllers.PaymentController;
import com.drivz.bookingService.dtos.*;
import com.drivz.bookingService.repositories.BookingRepository;
import com.drivz.bookingService.repositories.DriverRepository;
import com.drivz.bookingService.repositories.PassengerRepository;
import com.drivz.bookingService.util.CheckAuthority;
import com.drivz.bookingService.util.GeoUtil;
import com.drivz.bookingService.util.MockFare;
import com.drivz.commonLibrary.models.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class BookingServiceImpl implements BookingService {
//    private static final String LOCATION_SERVICE = "http://localhost:8484";

    private final PassengerRepository passengerRepository;
    private final BookingRepository bookingRepository;
    private final RestTemplate restTemplate;
    private final LocationServiceApi locationServiceApi;
    private final DriverRepository driverRepository;
    private final DrivzSocketApi drivzSocketApi;

    private final PaymentController paymentController;

    public BookingServiceImpl(PassengerRepository passengerRepository, BookingRepository bookingRepository, RestTemplate restTemplate, LocationServiceApi locationServiceApi,
                              DriverRepository driverRepository, DrivzSocketApi drivzSocketApi, PaymentController paymentController) {
        this.passengerRepository = passengerRepository;
        this.bookingRepository = bookingRepository;
        this.restTemplate = restTemplate;
        this.locationServiceApi = locationServiceApi;
        this.driverRepository = driverRepository;
        this.drivzSocketApi = drivzSocketApi;
        this.paymentController = paymentController;
    }

    @Override
    public CreateBookingResponseDto createBooking(CreateBookingRequestDto createBookingDto) {
        // take passenger from dto
        Optional<Passenger> optionalPassenger = passengerRepository.findById(createBookingDto.getPassengerId());

        // create new booking object 
        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.ASSIGNING_DRIVER)
                .startLocation(createBookingDto.getStartLocation())
                .endLocation(createBookingDto.getEndLocation())
                .passenger(optionalPassenger.get())
                .build();
        // save booking in db
        Booking saveBooking = bookingRepository.save(booking);

        // create driverRequestDto for find nearby driver
        NearbyDriverRequestDto request = NearbyDriverRequestDto.builder()
                .latitude(createBookingDto.getStartLocation().getLatitude())
                .longitude(createBookingDto.getStartLocation().getLongitude())
                .build();

        // here use rest template for communication 
//        ResponseEntity<DriverLocationDto[]> result = restTemplate.postForEntity(LOCATION_SERVICE + "/api/location/nearby/drivers", request, DriverLocationDto[].class);
//
//        if(result.getStatusCode().is2xxSuccessful() && result.getBody() != null) {
//            List<DriverLocationDto> driversLocations = List.of(result.getBody());
//            driversLocations.forEach(driverLocationDto -> {
//                System.out.println(driverLocationDto.getDriverId()+" lat: "+ driverLocationDto.getLatitude()+ " long: "+ driverLocationDto.getLongitude());
//            });
//        }

        processNearbyDriversAsync(request, createBookingDto.getPassengerId(), saveBooking.getId());

        // return booking response to controller
        return CreateBookingResponseDto.builder()
                .bookingId(saveBooking.getId())
                .bookingStatus(saveBooking.getBookingStatus().toString())
//                .driver(Optional.of(saveBooking.getDriver()))
                .build();
    }

    private void processNearbyDriversAsync(NearbyDriverRequestDto requestDto, long passengerId, Long bookingId) {
        Call<DriverLocationDto[]> call = locationServiceApi.getNearbyDrivers(requestDto);

        // how can we make async call

        call.enqueue(new Callback<DriverLocationDto[]>() {
            @Override
            public void onResponse(Call<DriverLocationDto[]> call, Response<DriverLocationDto[]> response) {
                System.out.println(call + " " + response);
                // sleep for testing -- asynchronous
                 /*   try { 
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }*/
                System.out.println(Arrays.toString(response.body()) + " " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    List<DriverLocationDto> driversLocations = List.of(response.body());
                    driversLocations.forEach(driverLocationDto -> {
                        System.out.println(driverLocationDto.getDriverId() + " lat: " + driverLocationDto.getLatitude() + " long: " + driverLocationDto.getLongitude());
                    });
                    raiseRiderRequestAsync(new RideRequestDto().builder().passengerId(passengerId).bookingId(bookingId).build());
                } else {
                    System.out.println("request failed " + response.message());
                }
            }

            @Override
            public void onFailure(Call<DriverLocationDto[]> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }

    private void raiseRiderRequestAsync(RideRequestDto requestDto) {
        Call<Boolean> call = drivzSocketApi.raiseRideRequest(requestDto);

        call.enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Boolean result = response.body();
                    System.out.println("Driver response is : " + result);
                } else {
                    System.out.println("request failed for raise request    " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }

    @Override
    public UpdateBookingResponseDto updateBooking(UpdateBookingRequestDto requestDto, long bookingId) {
        System.out.println(requestDto.toString());
        Optional<Driver> driver = driverRepository.findById(requestDto.getDriverId());

        bookingRepository.updateBookingById(bookingId, requestDto.getStatus(), driver.get(), requestDto.getOtp());

        Optional<Booking> booking = bookingRepository.findById(bookingId);

        return UpdateBookingResponseDto.builder()
                .bookingId(bookingId)
                .status(booking.get().getBookingStatus())
                .driver(Optional.ofNullable(booking.get().getDriver()))
                .build();
    }

    @Override
    public boolean startRide(StartRideSocketRequestDto dto) {
        Booking booking = bookingRepository.findById(dto.getBookingId())
                .orElseThrow();

        // NOTE: It will be valid, when client update booking status CAB_ARRIVED when driver reached passenger location
        if (booking.getBookingStatus() != BookingStatus.CAB_ARRIVED) {
            throw new IllegalStateException("Cab not arrived yet");
        }
        if (booking.getOtp().equals(dto.getOtp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        if (!booking.getDriver().getId().equals(dto.getDriverId())) {
            throw new SecurityException("Wrong Driver");
        }

        booking.setBookingStatus(BookingStatus.IN_RIDE);
        bookingRepository.save(booking);

        return true;
    }

    @Override
    @Transactional
    public boolean checkAndMarkCabArrived(CabArrivedCheckDto cabArrivedCheckDto) {
        Booking booking = bookingRepository.findById(cabArrivedCheckDto.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getBookingStatus() != BookingStatus.ASSIGNING_DRIVER) {
            return false;
        }

        if (booking.getDriver().getId().equals(cabArrivedCheckDto.getDriverId())) {
            throw new SecurityException("Driver mismatch");
        }


        double distance = GeoUtil.distanceInMeters(cabArrivedCheckDto.getDriverLat(), cabArrivedCheckDto.getDriverLng(),
                booking.getStartLocation().getLatitude(), booking.getStartLocation().getLongitude());

        if (distance <= 50) {
            booking.setBookingStatus(BookingStatus.CAB_ARRIVED);
            bookingRepository.save(booking);
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public RideCompletedResponseDto endRide(Long bookingId, EndRideRequestDto dto) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getBookingStatus() == BookingStatus.COMPLETED) {
            return RideCompletedResponseDto.from(booking);
        }

        if (booking.getBookingStatus() != BookingStatus.IN_RIDE) {
            throw new IllegalArgumentException("Ride not in progress");
        }

        if (!booking.getDriver().getId().equals(dto.getDriverId())) {
            throw new SecurityException("Driver mismatch");
        }

        booking.setBookingStatus(BookingStatus.COMPLETED);
        booking.setEndLocation(
                new ExactLocation().builder()
                        .latitude(dto.getLat())
                        .longitude(dto.getLng())
                        .build());
        

        bookingRepository.save(booking);
        
        return RideCompletedResponseDto.from(booking);
    }

    @Override
    @Transactional
    public RideCancelledResponse cancelRide(Long bookingId, CancelRideRequestDto dto) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));


        if (booking.getBookingStatus() == BookingStatus.IN_RIDE) {
            throw new IllegalStateException("Cannot cancel during ride");
        }
        if(booking.getBookingStatus() == BookingStatus.CANCELLED ||
        booking.getBookingStatus() == BookingStatus.COMPLETED){
            return new RideCancelledResponse().builder()
                    .bookingId(booking.getId())
                    .cancelledBy(dto.getRole())
                    .status(booking.getBookingStatus())
                    .reason(dto.getReason())
                    .build();
        }
        
        CheckAuthority.validateCancellationAuthority(booking,dto);

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Todo: here we need to add cancel request in DB
        return new RideCancelledResponse().builder()
                .bookingId(booking.getId())
                .cancelledBy(dto.getRole())
                .status(booking.getBookingStatus())
                .reason(dto.getReason())
                .build();
    }


}
