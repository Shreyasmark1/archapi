package com.thegoweb.archapi.db.repo;

import com.thegoweb.archapi.db.entity.OtpLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpLogRepository extends JpaRepository<OtpLogEntity, Long> {

    OtpLogEntity findByOlId(String olId);
}