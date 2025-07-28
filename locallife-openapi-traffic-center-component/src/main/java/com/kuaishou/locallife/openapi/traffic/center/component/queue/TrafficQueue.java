package com.kuaishou.locallife.openapi.traffic.center.component.queue;

import com.kuaishou.locallife.openapi.traffic.center.component.model.TrafficTask;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 流量暂存队列管理器，非线程安全，不要并发修改内部的LIST
 */
@Slf4j
@Component
public class TrafficQueue {

    private static final List<TrafficTask> TASK_LIST = new ArrayList<>();
    private static final Set<Long> SUCCESS_TASK_IDS = ConcurrentHashMap.newKeySet();

    /**
     * 初始化队列
     *
     * @param size 队列长度
     */
    public void initQueue(int size) {
        for (int i = 0; i < size; i++) {
            TrafficTask task = TrafficTask.builder()
                    .taskId((long) (i + 1))
                    .createTime(LocalDateTime.now())
                    .build();
            TASK_LIST.add(task);
        }
    }

    /**
     * 查询未成功的任务
     *
     * @param pageSize 单次获取的任务数量
     */
    public List<TrafficTask> getUnSuccessTasks(int pageSize) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be greater than 0");
        }
        List<TrafficTask> result = new ArrayList<>();
        for (TrafficTask task : TASK_LIST) {
            if (!SUCCESS_TASK_IDS.contains(task.getTaskId())) {
                result.add(task);
            }
            if (result.size() == pageSize) {
                break;
            }
        }
        return result;
    }

    /**
     * 添加成功任务，支持并发
     *
     * @param taskId 任务ID
     */
    public void addSuccessTask(Long taskId) {
        SUCCESS_TASK_IDS.add(taskId);
    }

    /**
     * 查询未释放成功任务数量
     */
    public long getUnSuccessTaskCount() {
        return TASK_LIST.size() - SUCCESS_TASK_IDS.size();
    }

    public int getTotalRequestCount() {
        return TASK_LIST.stream()
                .map(TrafficTask::getRequestCount)
                .reduce(0, Integer::sum);
    }

    public int getTotalFailCount() {
        return TASK_LIST.stream()
                .map(TrafficTask::getFailCount)
                .reduce(0, Integer::sum);
    }

    public int getTotalSuccessCount() {
        return SUCCESS_TASK_IDS.size();
    }

    /**
     * 清空队列
     */
    public void clearQueue() {
        TASK_LIST.clear();
        SUCCESS_TASK_IDS.clear();
    }

}
