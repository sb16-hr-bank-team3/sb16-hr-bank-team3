package com.team3.hrbank.backup.controller;

import com.team3.hrbank.backup.dto.request.BackupPageRequest;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.global.dto.CursorPageResponse;
import com.team3.hrbank.global.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "데이터 백업", description = "데이터 백업 관리 API")
public interface BackupApi {

    @Operation(
        summary = "데이터 백업",
        description = "데이터 백업을 실행합니다."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "백업 요청 성공"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "서버 오류",
            content = @Content(
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    BackupDto createBackup(
        @Parameter(hidden = true) HttpServletRequest request
    );

    @Operation(
        summary = "최근 완료된 백업 조회",
        description = "완료된 백업 중 종료 시간이 가장 최근인 이력을 조회합니다."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "204", description = "완료된 백업 없음", content = @Content),
        @ApiResponse(
            responseCode = "500",
            description = "서버 오류",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<BackupDto> getLatestBackup();

    @Operation(
        summary = "백업 이력 목록 조회",
        description = "검색, 정렬 및 커서 페이지네이션을 적용하여 백업 이력을 조회합니다."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "조회 성공"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "잘못된 요청",
            content = @Content(
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "서버 오류",
            content = @Content(
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    CursorPageResponse<BackupDto> getAllBackups(

        // Swagger에 검색 조건을 개별 파라미터로 표시합니다.
        @ParameterObject BackupSearchRequest request,

        // Swagger에 정렬 조건을 개별 파라미터로 표시합니다.
        @ParameterObject BackupSortRequest sortRequest,

        // Swagger에 cursor, idAfter, size를 표시합니다.
        @ParameterObject BackupPageRequest pageRequest
    );
}
