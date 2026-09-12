package com.example.shop.job;

import com.example.shop.service.CollectTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动时：将数据库中启用的采集任务注册到 Quartz 调度器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CollectTaskInitializer implements ApplicationRunner {

    private final CollectTaskService collectTaskService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            collectTaskService.scheduleEnabledTasks();
        } catch (Exception e) {
            log.error("启动注册采集任务失败", e);
        }
    }
}
