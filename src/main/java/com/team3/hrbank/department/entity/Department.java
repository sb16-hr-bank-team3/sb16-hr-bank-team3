package com.team3.hrbank.department.entity;

import java.time.LocalDate;

import com.team3.hrbank.global.entity.BaseUpdatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(
    name = "departments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_departments_name",
            columnNames = "name"
        )
    }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Department extends BaseUpdatableEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // java.sql.Date 변환 시 과거 시간대에 따라 날짜가 달라지므로 LocalDate를 직접 바인딩한다.
    @JdbcTypeCode(SqlTypes.LOCAL_DATE)
    @Column(name = "established_date", nullable = false)
    private LocalDate establishedDate;

    public Department(
        String name, String description, LocalDate establishedDate
    ) {
        this.name = name;
        this.description = description;
        this.establishedDate = establishedDate;
    }

    public void update(
        String name, String description, LocalDate establishedDate
    ) {
        this.name = name;
        this.description = description;
        this.establishedDate = establishedDate;
    }
}
