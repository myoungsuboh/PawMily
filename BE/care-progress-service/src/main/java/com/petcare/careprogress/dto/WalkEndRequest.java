package com.petcare.careprogress.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * POST .../walks/end 요청 본문.
 *
 * <p>1_spack.md: {@code pathPoints}(필수, item: WalkPathPoint). 2_ddd AGG-06 불변식
 * "pathPoints is not empty if status COMPLETED" 를 반영해 비어있지 않아야 한다.
 * <p>상한(@Size)은 대용량 배열의 단일 다중행 INSERT 가 바인드 파라미터 한도(65535)를 넘지 않게 한다
 * (좌표당 5 파라미터 × 10000 = 5만 < 65535).
 */
public record WalkEndRequest(
        @NotEmpty(message = "산책 경로 좌표는 하나 이상이어야 합니다")
        @Size(max = 10000, message = "산책 좌표가 너무 많습니다")
        @Valid
        List<WalkPathPointDto> pathPoints) {
}
