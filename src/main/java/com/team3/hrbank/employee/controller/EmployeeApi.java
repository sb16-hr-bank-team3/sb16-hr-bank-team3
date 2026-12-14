package com.team3.hrbank.employee.controller;

import com.team3.hrbank.employee.dto.request.EmployeeCountRequest;
import com.team3.hrbank.employee.dto.request.EmployeeCreateRequest;
import com.team3.hrbank.employee.dto.request.EmployeeDistributionRequest;
import com.team3.hrbank.employee.dto.request.EmployeeSearchRequest;
import com.team3.hrbank.employee.dto.request.EmployeeTrendRequest;
import com.team3.hrbank.employee.dto.request.EmployeeUpdateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDistributionDto;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.dto.response.EmployeeTrendDto;
import com.team3.hrbank.global.dto.CursorPageResponse;
import com.team3.hrbank.global.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "직원 관리", description = "직원 관리 API")
public interface EmployeeApi {

    @Operation(summary = "직원 등록", description = "새로운 직원을 등록합니다.")
    @RequestBody(content = @Content(
        mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
        encoding = @Encoding(name = "employee", contentType = MediaType.APPLICATION_JSON_VALUE)
    ))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "등록 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 또는 중복된 이메일",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "부서를 찾을 수 없음",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<EmployeeDto> create(EmployeeCreateRequest request, MultipartFile profile, @Parameter(hidden = true)HttpServletRequest httpServletRequest);

    @Operation(summary = "직원 상세 조회", description = "직원 상세 정보를 조회합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "404", description = "직원을 찾을 수 없음",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<EmployeeDto> findById(@Parameter(description = "직원 ID") Long id);

    @Operation(summary = "직원 수정", description = "직원 정보를 수정합니다.")
    @RequestBody(content = @Content(
        mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
        encoding = @Encoding(name = "employee", contentType = MediaType.APPLICATION_JSON_VALUE)
    ))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "수정 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 또는 중복된 이메일",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "직원 또는 부서를 찾을 수 없음",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<EmployeeDto> update(@Parameter(description = "직원 ID") Long id,
                                       EmployeeUpdateRequest request,
                                       MultipartFile profile,
                                       HttpServletRequest httpServletRequest);

    @Operation(summary = "직원 목록 조회", description = "직원 목록을 조회합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<CursorPageResponse<EmployeeDto>> findAll(@ParameterObject EmployeeSearchRequest request);

    @Operation(
        summary = "직원 수 조회",
        description = "지정된 조건에 맞는 직원 수를 조회합니다. " +
        "상태 필터링 및 입사일 기간 필터링이 가능합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Long> count(@ParameterObject EmployeeCountRequest request);

    @Operation(
        summary = "직원 분포 조회",
        description = "지정된 기준으로 그룹화된 직원 분포를 조회합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청 또는 지원하지 않는 그룹화 기준",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<EmployeeDistributionDto>> getDistribution(@ParameterObject EmployeeDistributionRequest request);

    @Operation(summary = "직원 수 추이 조회",
        description = "지정된 기간과 시간 단위별 직원 수 추이를 조회합니다. 파라미터가 없으면 최근 12개월 데이터를 반환합니다. 조회 시점은 최대 366개까지 가능합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<EmployeeTrendDto>> getTrend(@ParameterObject EmployeeTrendRequest request);

    @Operation(summary = "직원 삭제", description = "직원을 삭제하고 삭제 이력을 저장합니다.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "삭제 성공"),
        @ApiResponse(responseCode = "404", description = "직원을 찾을 수 없음",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "서버 오류",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> delete(
        @Parameter(description = "직원 ID") Long id,
        HttpServletRequest httpRequest
    );
}
