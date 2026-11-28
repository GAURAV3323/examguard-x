package com.examguard.security.threat.repository;

import com.examguard.security.threat.entity.SecurityThreat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityThreatRepository
        extends JpaRepository<SecurityThreat, Long> {

    List<SecurityThreat> findAllByOrderByDetectedAtDesc();

    List<SecurityThreat> findByUsernameOrderByDetectedAtDesc(
            String username
    );

    List<SecurityThreat> findBySeverityOrderByDetectedAtDesc(
            String severity
    );
}