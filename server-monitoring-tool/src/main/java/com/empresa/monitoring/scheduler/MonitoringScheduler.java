package com.empresa.monitoring.scheduler;

import com.empresa.monitoring.dto.response.MonitoringRunDTO;
import com.empresa.monitoring.dto.response.SchedulerStatusDTO;
import com.empresa.monitoring.service.CollectorOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.TimeZone;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
@RequiredArgsConstructor
public class MonitoringScheduler implements SchedulingConfigurer {

    private final CollectorOrchestrator collectorOrchestrator;

    @Value("${monitoring.schedule.cron:0 0 * * * *}")
    private String cronExpression;

    @Value("${monitoring.schedule.enabled:true}")
    private boolean enabled;

    private ScheduledTaskRegistrar taskRegistrar;
    private ScheduledFuture<?> scheduledFuture;

    private final AtomicReference<LocalDateTime> lastRunAt = new AtomicReference<>();
    private final AtomicReference<String> lastRunStatus = new AtomicReference<>("NONE");

    @Override
    public void configureTasks(ScheduledTaskRegistrar registrar) {
        this.taskRegistrar = registrar;
        if (enabled) {
            scheduleCronTask(registrar);
        } else {
            log.info("Monitoring scheduler is disabled");
        }
    }

    private void scheduleCronTask(ScheduledTaskRegistrar registrar) {
        registrar.addTriggerTask(
                this::runMonitoringCycle,
                triggerContext -> new CronTrigger(cronExpression, TimeZone.getTimeZone("UTC"))
                        .nextExecution(triggerContext)
        );
        log.info("Monitoring scheduler configured with cron: {}", cronExpression);
    }

    private void runMonitoringCycle() {
        if (!enabled) {
            log.debug("Scheduler is disabled, skipping run");
            return;
        }

        log.info("Scheduler triggered monitoring run");
        lastRunAt.set(LocalDateTime.now());

        try {
            MonitoringRunDTO result = collectorOrchestrator.executeRun("SCHEDULER");
            lastRunStatus.set(result.getStatus());
            log.info("Scheduled run completed: runId={}, status={}, success={}, failed={}",
                    result.getRunId(), result.getStatus(),
                    result.getSuccessCount(), result.getFailedCount());
        } catch (Exception e) {
            lastRunStatus.set("FAILED");
            log.error("Scheduled monitoring run failed: {}", e.getMessage(), e);
        }
    }

    public MonitoringRunDTO triggerManually() {
        log.info("Manual trigger requested");
        lastRunAt.set(LocalDateTime.now());
        MonitoringRunDTO result = collectorOrchestrator.executeRun("MANUAL");
        lastRunStatus.set(result.getStatus());
        return result;
    }

    public void updateCron(String newCron) {
        log.info("Updating cron expression: {} → {}", cronExpression, newCron);
        this.cronExpression = newCron;

        if (taskRegistrar != null && taskRegistrar.getScheduler() != null) {
            taskRegistrar.destroy();
            taskRegistrar.afterPropertiesSet();
        }
    }

    public SchedulerStatusDTO getStatus() {
        return SchedulerStatusDTO.builder()
                .enabled(enabled)
                .currentCron(cronExpression)
                .lastRunAt(lastRunAt.get())
                .lastRunStatus(lastRunStatus.get())
                .build();
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
