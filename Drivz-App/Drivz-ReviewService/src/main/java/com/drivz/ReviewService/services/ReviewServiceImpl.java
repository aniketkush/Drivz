package com.drivz.ReviewService.services;

import com.drivz.ReviewService.entities.Review;
import com.drivz.ReviewService.repositories.ReviewRepository;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.FetchNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {
   
    private final ReviewRepository reviewRepository;
   
    ReviewServiceImpl(ReviewRepository reviewRepository){
        this.reviewRepository = reviewRepository;
    }

    @Override
    public Review getReviewById(long id) {
        Review review ;
        try{
            Optional<Review> opReview = reviewRepository.findById(id);
            if(opReview.isEmpty()){
                throw new EntityNotFoundException("Review with given id "+id+" not found!");
            }
            review = opReview.get();
        }
        catch (Exception e){
            e.printStackTrace();
            if(e.getClass() == EntityNotFoundException.class){
                throw new EntityNotFoundException("Review with given id "+id+" not found!");
            }
            throw new FetchNotFoundException("Unable to fetch, Please try again!",id);
        }
        
        return review;
    }

    @Override
    public Review getReviewByBookingId(long bookingId) {
        return null;
    }

    @Override
    public List<Review> getAllReview() {
       return reviewRepository.findAll();
    }

    @Override
    public boolean deleteReviewById(long id) {
        try{
            this.reviewRepository.deleteById(id);
            return true;
        }
        catch(Exception e){
            return false;
        }
    }

    @Override
    public Review createReview(Review review) {
        return this.reviewRepository.save(review);
        
    }

    @Override
    public Review updateReview(long id, Review review) {
        Review oldReview = this.reviewRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        
        if(review.getRating()!=null){
            oldReview.setRating(review.getRating());
        }
        if(review.getContent()!=null){
            oldReview.setContent(review.getContent());
        }
        
        return this.reviewRepository.save(oldReview);
    }
}
