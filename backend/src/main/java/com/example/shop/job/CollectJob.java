package com.example.shop.job;

import com.example.shop.service.CollectService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Quartz 采集任务：从 JobDataMap 中取出任务 ID，调用采集流水线
 */
@Slf4j
@DisallowConcurrentExecution
public class CollectJob implements Job {

    @Autowired
    private CollectService collectService;

    @Override
    public void execute(JobExecutionContext context) {
        Object taskId = context.getMergedJobDataMap().get("taskId");
        if (taskId == null) {
            log.error("采集 Job 缺少 taskId 参数");
            return;
        }
        log.info("Quartz 触发采集任务: taskId={}", taskId);
        try {
            collectService.runTask(Long.parseLong(String.valueOf(taskId)), false);
        } catch (Exception e) {
            log.error("采集任务执行失败: taskId={}", taskId, e);
        }
    }
}
