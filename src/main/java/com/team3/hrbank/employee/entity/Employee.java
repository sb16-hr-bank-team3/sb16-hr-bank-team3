package com.team3.hrbank.employee.entity;

import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.global.entity.BaseUpdatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee extends BaseUpdatableEntity {

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, unique = true, updatable = false, length = 50)
    private String employeeNumber;

    @Column(nullable = false, length = 50)
    private String position;

    @Column(nullable = false)
    private LocalDate hireDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeeStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_image_id", unique = true)
    private FileMetadata profileImage;

    public Employee(String name, String email, String employeeNumber, String position, LocalDate hireDate, Department department, FileMetadata profileImage) {
        this.name = name;
        this.email = email;
        this.employeeNumber = employeeNumber;
        this.position = position;
        this.hireDate = hireDate;
        this.department = department;
        this.profileImage = profileImage;
        this.status = EmployeeStatus.ACTIVE;
    }

    public void update(String name, String email, Department department,
                       String position, LocalDate hireDate, EmployeeStatus status) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.position = position;
        this.hireDate = hireDate;
        this.status = status;
    }

    // 프로필 이미지 교체
    public void updateProfileImage(FileMetadata profileImage) {
        this.profileImage = profileImage;
    }
}
