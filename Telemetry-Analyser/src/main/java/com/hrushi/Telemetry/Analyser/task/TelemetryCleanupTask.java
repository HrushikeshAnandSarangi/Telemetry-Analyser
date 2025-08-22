package com.hrushi.Telemetry.Analyser.task;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TelemetryCleanupTask {
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void cleanupOldTelemetry(){
        LocalDateTime cutoff=LocalDateTime.now().minusMinutes(30);
        int deleted=entityManager.createQuery(
                "DELETE FROM TelemetryData t WHERE t.timestamp < :cutoff"
        ).setParameter("cutoff",cutoff)
                .executeUpdate();
        if(deleted>0){
            System.out.println("Clean UP: Deleted "+deleted+" old records");
        }
    }
}
