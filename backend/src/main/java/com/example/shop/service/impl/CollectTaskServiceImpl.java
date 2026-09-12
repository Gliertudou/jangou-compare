package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.CollectTaskRequest;
import com.example.shop.dto.vo.CollectLogVO;
import com.example.shop.dto.vo.CollectTaskVO;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.entity.CollectLog;
import com.example.shop.entity.CollectTask;
import com.example.shop.entity.Platform;
import com.example.shop.job.CollectJob;
import com.example.shop.mapper.CollectLogMapper;
import com.example.shop.mapper.CollectTaskMapper;
import com.example.shop.mapper.PlatformMapper;
import com.example.shop.service.CollectService;
import com.example.shop.service.CollectTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.CronExpression;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 采集任务服务实现：CRUD + Quartz 动态调度
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollectTaskServiceImpl implements CollectTaskService {

    private static final String JOB_GROUP = "collect";
    private static final String TRIGGER_GROUP = "collect";

    private final CollectTaskMapper collectTaskMapper;
    private final CollectLogMapper collectLogMapper;
    private final PlatformMapper platformMapper;
    private final Scheduler scheduler;
    private final CollectService collectService;

    @Override
    public PageVO<CollectTaskVO> adminPage(long page, long size) {
        Page<CollectTask> p = collectTaskMapper.selectPage(new Page<>(page, size),
                Wrappers.<CollectTask>lambdaQuery().orderByDesc(CollectTask::getId));
        Map<Long, String> platformNames = platformMapper.selectList(Wrappers.<Platform>lambdaQuery())
                .stream().collect(Collectors.toMap(Platform::getId, Platform::getName));
        return PageVO.of(p, task -> toVO(task, platformNames));
    }

    @Override
    public void adminCreate(CollectTaskRequest request) {
        validateCron(request.getCron());
        requirePlatform(request.getPlatformId());
        CollectTask task = new CollectTask();
        applyRequest(task, request);
        task.setEnabled(request.getEnabled() == null ? 1 : request.getEnabled());
        collectTaskMapper.insert(task);
        reschedule(task);
    }

    @Override
    public void adminUpdate(Long id, CollectTaskRequest request) {
        CollectTask task = requireTask(id);
        validateCron(request.getCron());
        requirePlatform(request.getPlatformId());
        applyRequest(task, request);
        if (request.getEnabled() != null) {
            task.setEnabled(request.getEnabled());
        }
        collectTaskMapper.updateById(task);
        reschedule(task);
    }

    @Override
    public void adminDelete(Long id) {
        CollectTask task = requireTask(id);
        unschedule(task.getId());
        collectTaskMapper.deleteById(task.getId());
    }

    @Override
    public void runManually(Long id) {
        // 异步触发，避免阻塞管理端请求
        CompletableFuture.runAsync(() -> collectService.runTask(id, true));
    }

    @Override
    public void scheduleEnabledTasks() {
        List<CollectTask> tasks = collectTaskMapper.selectList(
                Wrappers.<CollectTask>lambdaQuery().eq(CollectTask::getEnabled, 1));
        for (CollectTask task : tasks) {
            try {
                reschedule(task);
                log.info("采集任务已注册调度: id={} name={} cron={}", task.getId(), task.getName(), task.getCron());
            } catch (Exception e) {
                log.error("采集任务注册调度失败: id={}", task.getId(), e);
            }
        }
    }

    @Override
    public PageVO<CollectLogVO> logPage(long page, long size, Long taskId, Long platformId, String status) {
        Page<CollectLog> p = collectLogMapper.selectPage(new Page<>(page, size),
                Wrappers.<CollectLog>lambdaQuery()
                        .eq(taskId != null, CollectLog::getTaskId, taskId)
                        .eq(platformId != null, CollectLog::getPlatformId, platformId)
                        .eq(status != null && !status.isBlank(), CollectLog::getStatus, status)
                        .orderByDesc(CollectLog::getId));
        Map<Long, String> platformNames = platformMapper.selectList(Wrappers.<Platform>lambdaQuery())
                .stream().collect(Collectors.toMap(Platform::getId, Platform::getName));
        Map<Long, String> taskNames = collectTaskMapper.selectList(Wrappers.<CollectTask>lambdaQuery())
                .stream().collect(Collectors.toMap(CollectTask::getId, CollectTask::getName));
        return PageVO.of(p, collectLog -> {
            CollectLogVO vo = new CollectLogVO();
            vo.setId(collectLog.getId());
            vo.setTaskId(collectLog.getTaskId());
            vo.setTaskName(taskNames.get(collectLog.getTaskId()));
            vo.setPlatformId(collectLog.getPlatformId());
            vo.setPlatformName(platformNames.get(collectLog.getPlatformId()));
            vo.setStatus(collectLog.getStatus());
            vo.setMessage(collectLog.getMessage());
            vo.setItemsCount(collectLog.getItemsCount());
            vo.setCostMs(collectLog.getCostMs());
            vo.setCreatedAt(collectLog.getCreatedAt());
            return vo;
        });
    }

    /* ---------------- Quartz 调度 ---------------- */

    /** 重新注册调度（启用则注册，停用则移除），并回写下次执行时间 */
    private void reschedule(CollectTask task) {
        try {
            unschedule(task.getId());
            if (task.getEnabled() == null || task.getEnabled() != 1) {
                task.setNextRunTime(null);
                collectTaskMapper.updateById(task);
                return;
            }
            JobKey jobKey = jobKey(task.getId());
            JobDetail jobDetail = JobBuilder.newJob(CollectJob.class)
                    .withIdentity(jobKey)
                    .usingJobData("taskId", String.valueOf(task.getId()))
                    .storeDurably()
                    .build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey(task.getId()))
                    .withSchedule(CronScheduleBuilder.cronSchedule(task.getCron())
                            .withMisfireHandlingInstructionFireAndProceed())
                    .build();
            scheduler.scheduleJob(jobDetail, trigger);
            // 回写下次执行时间
            Date nextFireTime = trigger.getNextFireTime();
            if (nextFireTime == null) {
                Trigger stored = scheduler.getTrigger(triggerKey(task.getId()));
                if (stored != null) {
                    nextFireTime = stored.getNextFireTime();
                }
            }
            task.setNextRunTime(nextFireTime == null ? null
                    : LocalDateTime.ofInstant(nextFireTime.toInstant(), ZoneId.systemDefault()));
            collectTaskMapper.updateById(task);
        } catch (SchedulerException e) {
            throw new BusinessException("任务调度注册失败：" + e.getMessage());
        }
    }

    private void unschedule(Long taskId) {
        try {
            scheduler.deleteJob(jobKey(taskId));
        } catch (SchedulerException e) {
            log.warn("移除任务调度失败: taskId={}", taskId, e);
        }
    }

    private JobKey jobKey(Long taskId) {
        return JobKey.jobKey("collectTask-" + taskId, JOB_GROUP);
    }

    private TriggerKey triggerKey(Long taskId) {
        return TriggerKey.triggerKey("collectTrigger-" + taskId, TRIGGER_GROUP);
    }

    /* ---------------- 校验与转换 ---------------- */

    private void validateCron(String cron) {
        if (!CronExpression.isValidExpression(cron)) {
            throw new BusinessException("cron 表达式不合法（Quartz 格式，如：0 0/30 * * * ?）");
        }
    }

    private void requirePlatform(Long platformId) {
        Platform platform = platformMapper.selectById(platformId);
        if (platform == null) {
            throw new BusinessException(404, "平台不存在");
        }
    }

    private CollectTask requireTask(Long id) {
        CollectTask task = collectTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(404, "采集任务不存在");
        }
        return task;
    }

    private void applyRequest(CollectTask task, CollectTaskRequest request) {
        task.setName(request.getName());
        task.setPlatformId(request.getPlatformId());
        task.setCron(request.getCron());
        task.setRetryCount(request.getRetryCount() == null ? 0 : request.getRetryCount());
        task.setTimeoutSeconds(request.getTimeoutSeconds() == null ? 30 : request.getTimeoutSeconds());
    }

    private CollectTaskVO toVO(CollectTask task, Map<Long, String> platformNames) {
        CollectTaskVO vo = new CollectTaskVO();
        vo.setId(task.getId());
        vo.setName(task.getName());
        vo.setPlatformId(task.getPlatformId());
        vo.setPlatformName(platformNames.get(task.getPlatformId()));
        vo.setCron(task.getCron());
        vo.setEnabled(task.getEnabled());
        vo.setRetryCount(task.getRetryCount());
        vo.setTimeoutSeconds(task.getTimeoutSeconds());
        vo.setLastRunTime(task.getLastRunTime());
        vo.setNextRunTime(task.getNextRunTime());
        vo.setCreatedAt(task.getCreatedAt());
        return vo;
    }
}
