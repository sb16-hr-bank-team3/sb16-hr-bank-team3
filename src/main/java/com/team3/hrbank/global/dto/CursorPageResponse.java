package com.team3.hrbank.global.dto;

import java.util.List;

// 목록 조회 공통 커서 페이지 응답: content에 각 도메인 Dto가 들어간다
public record CursorPageResponse<T>(
    List<T> content,
    String nextCursor,
    Long nextIdAfter,
    int size,
    long totalElements,
    boolean hasNext
) {
}
