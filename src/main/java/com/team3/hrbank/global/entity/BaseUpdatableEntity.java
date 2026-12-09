package com.team3.hrbank.global.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreUpdate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class BaseUpdatableEntity extends BaseEntity {

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Override
    protected void initializeTimestamps() {
        super.initializeTimestamps();
        this.updatedAt = getCreatedAt();
    }

    @PreUpdate
    protected void updateUpdatedAt() {
        this.updatedAt = LocalDateTime.now();
    }
}
