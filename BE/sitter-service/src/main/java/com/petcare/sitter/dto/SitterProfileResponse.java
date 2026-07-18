package com.petcare.sitter.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.petcare.sitter.domain.Review;
import com.petcare.sitter.domain.Sitter;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * 시터 프로필 응답 (GET /sitters/{sitterId} → 200).
 *
 * <p>1_spack.md 응답 정의를 그대로 따른다:
 * {@code sitterId, name, profileImageUrl, experience, careStyle, availablePetTypes[],
 *  availableDates[], reviews[ReviewSummary], careTypesOffered[]}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SitterProfileResponse(
        UUID sitterId,
        String name,
        String profileImageUrl,
        String experience,
        String careStyle,
        List<String> availablePetTypes,
        List<LocalDate> availableDates,
        List<ReviewSummary> reviews,
        List<String> careTypesOffered) {

    /** 후기 요약 (item: ReviewSummary). 예시: {@code {"reviewId","rating":5,"comment"}} */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ReviewSummary(UUID reviewId, Integer rating, String comment) {
        public static ReviewSummary from(Review r) {
            return new ReviewSummary(r.getId(), r.getRating(), r.getComment());
        }
    }

    public static SitterProfileResponse from(
            Sitter sitter,
            List<String> availablePetTypes,
            List<LocalDate> availableDates,
            List<String> careTypesOffered,
            List<Review> reviews) {
        return new SitterProfileResponse(
                sitter.getId(),
                sitter.getName(),
                sitter.getProfileImageUrl(),
                sitter.getExperience(),
                sitter.getCareStyle(),
                availablePetTypes,
                availableDates,
                reviews.stream().map(ReviewSummary::from).toList(),
                careTypesOffered);
    }
}
