package com.team3.hrbank.backup.entity;

import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.global.entity.BaseUpdatableEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(name = "backups")
public class Backup extends BaseUpdatableEntity {

    @Column(name = "worker", nullable = false)
    private String worker;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "ended_at", nullable = true)
    private Instant endedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BackupStatus status;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "file_id", unique = true)
    private FileMetadata file;

    public Backup(String worker, Instant startedAt) {
        this.worker = worker;
        this.startedAt = startedAt;
        this.status = BackupStatus.IN_PROGRESS;
    }

    public void complete(FileMetadata file, Instant endedAt) {
        validateInProgress();
        this.status = BackupStatus.COMPLETED;
        this.file = file;
        this.endedAt = endedAt;
    }

    public void skip(Instant endedAt) {
        validateInProgress();
        this.status = BackupStatus.SKIPPED;
        this.endedAt = endedAt;
    }

    public void fail(FileMetadata file, Instant endedAt) {
        validateInProgress();
        this.status = BackupStatus.FAILED;
        this.file = file;
        this.endedAt = endedAt;
    }

    private void validateInProgress() {
        if (this.status != BackupStatus.IN_PROGRESS) {
            throw new IllegalStateException("진행 중인 백업만 상태를 변경할 수 있습니다.");
        }
    }
}
