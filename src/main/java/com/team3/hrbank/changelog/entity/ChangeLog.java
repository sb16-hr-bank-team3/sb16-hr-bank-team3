package com.team3.hrbank.changelog.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "change_logs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChangeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 직원 삭제 후에도 사번을 보여주기 위해 저장 시점의 사번을 남긴다
    @Column(name = "employee_number", nullable = false, length = 50)
    private String employeeNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false)
    private ChangeLogType type;

    @Column(columnDefinition = "TEXT")
    private String memo;

    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    @OneToMany(mappedBy = "changeLog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChangeLogDiff> diffs = new ArrayList<>();

    public ChangeLog(String employeeNumber, ChangeLogType type, String memo, String ipAddress) {
        this.employeeNumber = employeeNumber;
        this.type = type;
        this.memo = memo;
        this.ipAddress = ipAddress;
        this.changedAt = LocalDateTime.now();
    }

    public void addDiff(String propertyName, String beforeValue, String afterValue) {
        diffs.add(new ChangeLogDiff(this, propertyName, beforeValue, afterValue));
    }
}
