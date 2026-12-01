package com.EnSe.Movienatic.controller;

import com.EnSe.Movienatic.dto.ReviewDto;
import com.EnSe.Movienatic.dto.ReviewRequest;
import com.EnSe.Movienatic.dto.UpdateReviewRequest;
import com.EnSe.Movienatic.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/{userId}/reviews")
public class ReviewController {

    private final UserService userService;

    public ReviewController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("")
    public ResponseEntity<ReviewDto> addReview(@PathVariable("userId") Long userId,
            @RequestBody ReviewRequest request) {
        ReviewDto created = userService.addReview(userId, request.getMovieId(), request.getContent(),
                request.getRating());
        // Se devuelve en el body la reseña creada para que el frontend lo muestre
        // inmediatamente sin tener que hacer otra petición GET
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{reviewId}")
    public ResponseEntity<?> updateReview(@PathVariable("userId") Long userId,
            @PathVariable("reviewId") Long reviewId, @RequestBody UpdateReviewRequest request) {
        userService.updateReview(userId, reviewId, request);
        return ResponseEntity.ok().body("Reseña actualizada correctamente");
    }

    @GetMapping("")
    public ResponseEntity<?> getReviews(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(userService.getReviews(userId));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReview(@PathVariable("userId") Long userId,
            @PathVariable("reviewId") Long reviewId) {
        userService.deleteReview(userId, reviewId);
        return ResponseEntity.ok().body("Reseña eliminada correctamente");
    }

    @GetMapping("/votes")
    public ResponseEntity<?> getVotes(@PathVariable("userId") Long userId,
            @RequestParam(value = "movieId", required = false) Long movieId) {
        return ResponseEntity.ok(userService.getReviewVotes(userId, movieId));
    }

    @PatchMapping("/{reviewId}/like")
    public ResponseEntity<?> likeReview(@PathVariable("userId") Long userId,
            @PathVariable("reviewId") Long reviewId) {
        String message = userService.likeReview(userId, reviewId);
        return ResponseEntity.ok().body(message);
    }

    @PatchMapping("/{reviewId}/dislike")
    public ResponseEntity<?> dislikeReview(@PathVariable("userId") Long userId,
            @PathVariable("reviewId") Long reviewId) {
        String message = userService.dislikeReview(userId, reviewId);
        return ResponseEntity.ok().body(message);
    }
}
