package com.team3.hrbank.changelog.controller;

import com.team3.hrbank.changelog.dto.request.ChangeLogCountRequest;
import com.team3.hrbank.changelog.dto.request.ChangeLogSearchRequest;
import com.team3.hrbank.changelog.dto.response.ChangeLogDetailDto;
import com.team3.hrbank.changelog.dto.response.ChangeLogDto;
import com.team3.hrbank.changelog.service.ChangeLogService;
import com.team3.hrbank.global.dto.CursorPageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/change-logs")
@RequiredArgsConstructor
public class ChangeLogController implements ChangeLogApi {

    private final ChangeLogService changeLogService;

    @Override
    @GetMapping
    public ResponseEntity<CursorPageResponse<ChangeLogDto>> findAll(
        @ModelAttribute ChangeLogSearchRequest request
    ) {
        return ResponseEntity.ok(changeLogService.findAll(request));
    }

    @Override
    @GetMapping("/count")
    public ResponseEntity<Long> count(@ModelAttribute ChangeLogCountRequest request) {
        return ResponseEntity.ok(changeLogService.count(request));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<ChangeLogDetailDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(changeLogService.findById(id));
    }
}
