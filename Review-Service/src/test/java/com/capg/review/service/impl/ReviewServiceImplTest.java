package com.capg.review.service.impl;

import com.capg.review.client.MentorClient;
import com.capg.review.dto.request.ReviewRequest;
import com.capg.review.dto.response.ReviewResponse;
import com.capg.review.entity.Review;
import com.capg.review.exception.ResourceNotFoundException;
import com.capg.review.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private MentorClient mentorClient;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review review;
    private ReviewRequest reviewRequest;

    @BeforeEach
    void setUp() {
        review = new Review();
        review.setId(1L);
        review.setMentorId(10L);
        //review.setMenteeId(20L);
        review.setRating(4);
        review.setComment("Great mentor!");

        reviewRequest = new ReviewRequest();
        reviewRequest.setMentorId(10L);
        //reviewRequest.setMenteeId(20L);
        reviewRequest.setRating(4);
        reviewRequest.setComment("Great mentor!");
    }

    @Test
    void testAddReview_Success() {
        // Mock mentor existence object (could be anything non-null)
        when(mentorClient.getMentorById(10L)).thenReturn(new Object());
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        when(reviewRepository.findByMentorId(10L)).thenReturn(List.of(review));

        ReviewResponse response = reviewService.addReview(reviewRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(4, response.getRating());

        verify(reviewRepository, times(1)).save(any(Review.class));
        verify(mentorClient, times(1)).updateMentorRating(10L, 4.0);
    }

    @Test
    void testAddReview_MentorNotFound() {
        when(mentorClient.getMentorById(10L)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.addReview(reviewRequest));

        verify(reviewRepository, never()).save(any(Review.class));
        verify(mentorClient, never()).updateMentorRating(anyLong(), anyDouble());
    }

    @Test
    void testGetReviewsByMentor_Success() {
        when(mentorClient.getMentorById(10L)).thenReturn(new Object());
        when(reviewRepository.findByMentorId(10L)).thenReturn(List.of(review));

        List<ReviewResponse> responses = reviewService.getReviewsByMentor(10L);

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
        assertEquals(4, responses.get(0).getRating());
    }

    @Test
    void testGetReviewsByMentor_NotFound() {
        when(mentorClient.getMentorById(10L)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> reviewService.getReviewsByMentor(10L));
    }
}
