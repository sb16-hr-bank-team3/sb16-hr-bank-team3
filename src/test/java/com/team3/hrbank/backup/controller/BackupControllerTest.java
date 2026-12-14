package com.team3.hrbank.backup.controller;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.file.entity.FileMetadata;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BackupControllerTest {

    private static final String LATEST_URL = "/api/backups/latest";
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BackupRepository backupRepository;

    @Test
    void latestReturnsMostRecentlyCompletedBackup() throws Exception {
        Backup latest = saveCompletedBackup(START.plusSeconds(20), START.plusSeconds(30));
        saveCompletedBackup(START, START.plusSeconds(10));
        Backup skipped = new Backup("system", START.plusSeconds(40));
        skipped.skip(START.plusSeconds(41));
        backupRepository.save(skipped);

        mockMvc.perform(get(LATEST_URL))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(latest.getId()))
            .andExpect(jsonPath("$.worker").value("system"))
            .andExpect(jsonPath("$.startedAt").value(latest.getStartedAt().toString()))
            .andExpect(jsonPath("$.endedAt").value(latest.getEndedAt().toString()))
            .andExpect(jsonPath("$.status").value("COMPLETED"))
            .andExpect(jsonPath("$.fileId").value(latest.getFile().getId()));
    }

    @Test
    void latestReturnsNoContentBeforeFirstBackup() throws Exception {
        mockMvc.perform(get(LATEST_URL))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));
    }

    @Test
    void latestIgnoresFailedAndInProgressBackups() throws Exception {
        Backup failed = new Backup("system", START.minusSeconds(20));
        failed.fail(null, START.minusSeconds(10));
        backupRepository.save(failed);
        backupRepository.save(new Backup("system", START));

        mockMvc.perform(get(LATEST_URL))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));
    }

    private Backup saveCompletedBackup(Instant startedAt, Instant endedAt) {
        Backup backup = new Backup("system", startedAt);
        backup.complete(new FileMetadata("employees.csv", "text/csv", 100L), endedAt);
        return backupRepository.save(backup);
    }
}
