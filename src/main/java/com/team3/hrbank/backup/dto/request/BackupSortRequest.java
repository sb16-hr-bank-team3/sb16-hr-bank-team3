package com.team3.hrbank.backup.dto.request;

import jakarta.validation.constraints.Pattern;

import java.util.Locale;

// 백업 이력 목록 조회에 필요한 정렬 조건을 정의합니다.
public record BackupSortRequest(

    // 지원하는 정렬 기준만 허용합니다.
    @Pattern(
        regexp = "startedAt|endedAt",
        message = "정렬 기준은 startedAt 또는 endedAt이어야 합니다."
    )
    String sortField,

    // 지원하는 정렬 방향만 허용합니다.
    @Pattern(
        regexp = "ASC|DESC",
        message = "정렬 방향은 ASC 또는 DESC이어야 합니다."
    )
    String sortDirection

) {

    public BackupSortRequest {

        // 정렬 기준이 생략되면 시작 시간을 기준으로 설정합니다.
        if (sortField == null) {
            sortField = "startedAt";
        }

        // 정렬 방향이 생략되면 내림차순을 적용합니다.
        if (sortDirection == null) {
            sortDirection = "DESC";
        } else {
            // 소문자로 전달된 정렬 방향도 허용합니다.
            sortDirection = sortDirection.toUpperCase(Locale.ROOT);
        }
    }
}
