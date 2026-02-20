package com.drivz.ReviewService.adapters;

import com.drivz.ReviewService.dtos.CreateReviewDto;
import com.drivz.ReviewService.entities.Booking;
import com.drivz.ReviewService.entities.Review;
import com.drivz.ReviewService.repositories.BookingRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CreateReviewDtoToReviewAdaptorImpl implements CreateReviewDtoToReviewAdapter{
    private final BookingRepository bookingRepository;
    
    public CreateReviewDtoToReviewAdaptorImpl(BookingRepository bookingRepository){
        this.bookingRepository = bookingRepository;
    }
    
    @Override
    public Review convertDto(CreateReviewDto createReviewDto) {
        Optional<Booking> op = bookingRepository.findById(createReviewDto.getBookingId());
        return op.map(booking -> Review.builder()
                .rating(createReviewDto.getRating())
                .content(createReviewDto.getContent())
                .booking(booking)
                .build()).orElse(null);

    }
}
