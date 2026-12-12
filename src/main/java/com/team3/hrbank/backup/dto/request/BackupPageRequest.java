package com.team3.hrbank.backup.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

public record BackupPageRequest(

    // 이전 페이지의 마지막 요소의 ID
    @Positive(message = "ID는 양수여야 합니다.")
    Long idAfter,

    // 이전 페이지의 마지막 요소의 정렬 기준값
    String cursor,

    // 한 페이지에서 조회할 데이터 개수
    @Min(value = 1, message = "페이지 크기는 1 이상이어야 합니다.")
    @Max(value = 100, message = "페이지 크기는 100 이하여야 합니다.")
    Integer size

) {

    public BackupPageRequest {

        // 페이지 크기를 전달하지 않으면 기본값 10을 적용합니다.
        if (size == null) {
            size = 10;
        }
    }
}
