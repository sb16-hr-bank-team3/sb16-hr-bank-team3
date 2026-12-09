package com.team3.hrbank.changelog.entity;

import com.team3.hrbank.global.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "change_log_diffs",
    uniqueConstraints = @UniqueConstraint(columnNames = {"change_log_id", "property_name"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChangeLogDiff extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "change_log_id", nullable = false)
    private ChangeLog changeLog;

    @Column(name = "property_name", nullable = false, length = 50)
    private String propertyName;

    @Column(name = "before_value")
    private String beforeValue;

    @Column(name = "after_value")
    private String afterValue;

    ChangeLogDiff(ChangeLog changeLog, String propertyName, String beforeValue, String afterValue) {
        this.changeLog = changeLog;
        this.propertyName = propertyName;
        this.beforeValue = beforeValue;
        this.afterValue = afterValue;
    }
}
