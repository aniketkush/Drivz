package com.drivz.ReviewService.dtos;


import lombok.*;

import java.util.Date;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
public class ReviewDto {
    private long id;
    private String content;
    private double rating;
    private long booking;
    private Date createdAt;
    private Date updatedAt;
    
}
