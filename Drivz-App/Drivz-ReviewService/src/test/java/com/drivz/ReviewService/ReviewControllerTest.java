package com.drivz.ReviewService;

import com.drivz.ReviewService.adapters.CreateReviewDtoToReviewAdapter;
import com.drivz.ReviewService.controller.ReviewController;
import com.drivz.ReviewService.dtos.CreateReviewDto;

import com.drivz.ReviewService.entities.Booking;
import com.drivz.ReviewService.entities.Review;
import com.drivz.ReviewService.services.ReviewService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class ReviewControllerTest {

    @InjectMocks
    private ReviewController reviewController;
    @Mock
    private ReviewService reviewService;

    @Mock
    private CreateReviewDtoToReviewAdapter createReviewDtoToReviewAdapter;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testFindReviewById() {
        long reviewId = 1L;
        Review mockReview = Review.builder().build();
        mockReview.setId(reviewId);
        mockReview.setRating(3.5);

        // mocking
        when(reviewService.getReviewById(reviewId)).thenReturn(mockReview);

        //  perform the task
        ResponseEntity<?> response = reviewController.findReviewById(reviewId);

        // assertions
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Review returnReview = (Review) response.getBody();

        assertEquals(reviewId, returnReview.getId());

    }

    @Test
    public void testCreateReview() {
        CreateReviewDto reviewDto = new CreateReviewDto();
        Booking booking = Booking.builder().build();
        booking.setId(1L);

        reviewDto.setBookingId(booking.getId());

        Review incomingReview = Review.builder()
                .content("this is testing")
                .rating(4.2)
                .booking(booking)
                .build();

        when(createReviewDtoToReviewAdapter.convertDto(reviewDto)).thenReturn(incomingReview);

        // Set timestamps explicitly to match expectations
        LocalDateTime now = LocalDateTime.now();
        Review savedReview = Review.builder()
                
                .content(incomingReview.getContent())
                .rating(incomingReview.getRating())
                .booking(incomingReview.getBooking())
                .build();
            savedReview.setId(incomingReview.getId());
        when(reviewService.createReview(incomingReview)).thenReturn(savedReview);

        ResponseEntity<?> response = reviewController.createReview(reviewDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
//        assertTrue(response.getBody() instanceof ReviewDto);

//        ReviewDto returnReview = (ReviewDto) response.getBody();
//        assertEquals(savedReview.getId(), returnReview.getId());
//        assertEquals(savedReview.getContent(), returnReview.getContent());
//        assertEquals(savedReview.getRating(), returnReview.getRating());
//        assertEquals(savedReview.getBooking().getId(), returnReview.getBooking());
//        assertEquals(savedReview.getCreatedAt(), returnReview.getCreatedAt());
//        assertEquals(savedReview.getUpdatedAt(), returnReview.getUpdatedAt());
    }
}
