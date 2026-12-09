package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.entity.Backup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BackupRepository extends JpaRepository<Backup, Integer> {

}
