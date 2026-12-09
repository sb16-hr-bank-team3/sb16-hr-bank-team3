package com.team3.hrbank.changelog.repository;

import com.team3.hrbank.changelog.entity.ChangeLogDiff;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChangeLogDiffRepository extends JpaRepository<ChangeLogDiff, Long> {
}
