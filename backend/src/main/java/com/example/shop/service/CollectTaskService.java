package com.example.shop.service;

import com.example.shop.dto.request.CollectTaskRequest;
import com.example.shop.dto.vo.CollectLogVO;
import com.example.shop.dto.vo.CollectTaskVO;
import com.example.shop.dto.vo.PageVO;

/**
 * 采集任务服务
 */
public interface CollectTaskService {

    PageVO<CollectTaskVO> adminPage(long page, long size);

    void adminCreate(CollectTaskRequest request);

    void adminUpdate(Long id, CollectTaskRequest request);

    void adminDelete(Long id);

    /** 手动触发一次执行（异步） */
    void runManually(Long id);

    /** 应用启动时：将所有启用任务注册到 Quartz */
    void scheduleEnabledTasks();

    /** 日志分页查询 */
    PageVO<CollectLogVO> logPage(long page, long size, Long taskId, Long platformId, String status);
}
