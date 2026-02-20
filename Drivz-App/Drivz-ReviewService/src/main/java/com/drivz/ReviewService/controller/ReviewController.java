package com.drivz.ReviewService.controller;

import com.drivz.ReviewService.adapters.CreateReviewDtoToReviewAdapter;
import com.drivz.ReviewService.dtos.CreateReviewDto;
import com.drivz.ReviewService.entities.Review;
import com.drivz.ReviewService.services.ReviewService;
import com.drivz.ReviewService.dtos.ReviewDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController 
@RequestMapping("/api/review")
public class ReviewController {
    private final ReviewService reviewService;
    private final CreateReviewDtoToReviewAdapter createReviewDtoToReviewAdapter;
    
    ReviewController(ReviewService reviewService, CreateReviewDtoToReviewAdapter createReviewDtoToReviewAdapter){
        this.reviewService = reviewService;
        this.createReviewDtoToReviewAdapter = createReviewDtoToReviewAdapter;
    }
    
    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody CreateReviewDto createReviewDto){
       try{
           Review newReview = this.reviewService.createReview(this.createReviewDtoToReviewAdapter.convertDto(createReviewDto));
           if(newReview == null){
               return new ResponseEntity<>("Invalid Argument!",HttpStatus.BAD_REQUEST);
           }
           ReviewDto response = ReviewDto.builder()
                   .id(newReview.getId())
                   .content(newReview.getContent())
                   .rating(newReview.getRating())
                   .booking(newReview.getBooking().getId())
                   .createdAt(newReview.getCreatedAt())
                   .updatedAt(newReview.getUpdatedAt())
                   .build();
           return new ResponseEntity<>(response, HttpStatus.CREATED);
       }
       catch (Exception e){
           return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
       }
    }
    
    @GetMapping("/{reviewId}")
    public ResponseEntity<?> findReviewById(@PathVariable long reviewId){
        try{
            Review result = this.reviewService.getReviewById(reviewId);
            return new ResponseEntity<>(result,HttpStatus.OK);
        }
        catch(Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getAllReviews(){
        List<Review> allReview = this.reviewService.getAllReview();
        return new ResponseEntity<>(allReview,HttpStatus.OK);
    }
    
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReviewById(@PathVariable long reviewId){
        try{
            boolean isDeleted = this.reviewService.deleteReviewById(reviewId);
            if(isDeleted){
                return new ResponseEntity<>("Review deleted successfully!",HttpStatus.OK);
            }
            return new ResponseEntity<>("Unable to deleted review!",HttpStatus.INTERNAL_SERVER_ERROR);
        }
        catch (Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PutMapping("/{reviewId}")
    public ResponseEntity<?> updateReview(@PathVariable long reviewId, @RequestBody Review review){
        try{
            Review resultUpdated = this.reviewService.updateReview(reviewId, review);
            return new ResponseEntity<>(resultUpdated,HttpStatus.OK);
        }
        catch (Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    
}
