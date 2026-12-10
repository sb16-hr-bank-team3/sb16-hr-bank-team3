package com.team3.hrbank.changelog.entity;

import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.global.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "change_logs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChangeLog extends BaseEntity {

    // 직원이 삭제되면 DB에서 employee_id를 NULL로 바꾸고 이력은 남긴다
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Employee employee;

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

    @OneToMany(mappedBy = "changeLog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChangeLogDiff> diffs = new ArrayList<>();

    public ChangeLog(Employee employee, ChangeLogType type, String memo, String ipAddress) {
        this.employee = employee;
        this.employeeNumber = employee.getEmployeeNumber();
        this.type = type;
        this.memo = memo;
        this.ipAddress = ipAddress;
    }

    public void addDiff(String propertyName, String beforeValue, String afterValue) {
        diffs.add(new ChangeLogDiff(this, propertyName, beforeValue, afterValue));
    }
}
