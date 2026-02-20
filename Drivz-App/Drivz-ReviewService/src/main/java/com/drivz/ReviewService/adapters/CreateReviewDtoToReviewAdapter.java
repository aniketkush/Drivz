package com.drivz.ReviewService.adapters;

import com.drivz.ReviewService.dtos.CreateReviewDto;

import com.drivz.ReviewService.entities.Review;
import org.springframework.stereotype.Component;

@Component
public interface CreateReviewDtoToReviewAdapter {

    Review convertDto(CreateReviewDto createReviewDto);
}
