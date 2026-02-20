package com.drivz.ReviewService.services;

import com.drivz.ReviewService.entities.Review;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ReviewService {
    Review getReviewById(long id);
    
    Review getReviewByBookingId(long bookingId);
    
    List<Review> getAllReview();
    
    boolean deleteReviewById(long id);
    
    Review createReview(Review review);
    
    Review updateReview(long id,Review review);
    
}
