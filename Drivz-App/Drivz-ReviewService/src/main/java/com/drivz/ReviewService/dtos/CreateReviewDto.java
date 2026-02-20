package com.drivz.ReviewService.dtos;


import lombok.*;

@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CreateReviewDto {
    private String content;
    private double rating;
    private long bookingId;

}
