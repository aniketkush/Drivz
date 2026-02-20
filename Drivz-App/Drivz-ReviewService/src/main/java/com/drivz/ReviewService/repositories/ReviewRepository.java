package com.drivz.ReviewService.repositories;

import com.drivz.ReviewService.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review,Long> {
   
    Integer countAllByRatingIsLessThanEqual(Integer rating);
    
    List<Review> findAllByRatingLessThanEqual(Integer rating);
    
    List<Review> findAllByCreatedAtBefore(Date data);
}
