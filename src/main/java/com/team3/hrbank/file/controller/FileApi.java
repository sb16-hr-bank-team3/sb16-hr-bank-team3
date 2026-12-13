package com.team3.hrbank.file.controller;

import com.team3.hrbank.global.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

@Tag(name = "파일 관리", description = "파일 관리 API")
public interface FileApi {

    @Operation(
        summary = "파일 다운로드",
        description = "파일 ID로 파일을 원래 이름으로 다운로드합니다."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "다운로드 성공",
            content = @Content(mediaType = "application/octet-stream")
        ),
        @ApiResponse(
            responseCode = "404",
            description = "파일을 찾을 수 없음",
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
    ResponseEntity<Resource> download(
        @Parameter(description = "파일 ID", example = "1") Long id
    ) throws IOException;
}
