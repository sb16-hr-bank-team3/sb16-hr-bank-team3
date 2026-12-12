package com.team3.hrbank.backup.dto.request;

import jakarta.validation.constraints.Pattern;

import java.util.Locale;

public record BackupSortRequest(

    @Pattern(
        regexp = "startedAt|endedAt|status",
        message = "정렬 기준은 startedAt, endedAt 또는 status이어야 합니다."
    )
    String sortField,

    @Pattern(
        regexp = "ASC|DESC",
        message = "정렬 방향은 ASC 또는 DESC이어야 합니다."
    )
    String sortDirection

) {

    public BackupSortRequest {

        if (sortField == null) {
            sortField = "startedAt";
        }

        if (sortDirection == null) {
            sortDirection = "DESC";
        } else {
            sortDirection = sortDirection.toUpperCase(Locale.ROOT);
        }
    }
}
