package com.kuaishou.locallife.openapi.traffic.center.component.queue;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * 流量暂存队列管理器，使用DelayQueue和PriorityQueue来管理任务
 * * @author jiangzhongren <wb_jiangzhongren@kuaishou.com>
 * Created on 2025-07-18
 */
@Slf4j
@Component
public class TrafficQueue {

    private final DelayQueue<TrafficTask> taskQueue = new DelayQueue<>();
    private final ConcurrentHashMap<Long, TrafficTask> taskMap = new ConcurrentHashMap<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private final AtomicInteger currentCaseId = new AtomicInteger(0);
    private final AtomicInteger previousCaseId = new AtomicInteger(0);
    private final AtomicInteger nextCaseId = new AtomicInteger(1);

    /**
     * 添加任务到队列
     */
    public boolean addTask(TrafficTask task) {
//        lock.writeLock().lock();
        try {
            if (taskMap.containsKey(task.getTaskId())) {
                log.warn("Task already exists: {}", task.getTaskId());
                return false;
            }

            taskQueue.offer(task);
            taskMap.put(task.getTaskId(), task);
            log.info("Added task to queue: taskId={}, caseId={}, priority={}",
                    task.getTaskId(), task.getCaseId(), task.getPriority());
            return true;
        } finally {
//            lock.writeLock().unlock();
        }
    }

    /**
     * 批量添加任务
     */
    public int addTasks(List<TrafficTask> tasks) {
        int successCount = 0;
        for (TrafficTask task : tasks) {
            if (addTask(task)) {
                successCount++;
            }
        }
        return successCount;
    }

    /**
     * 获取下一个待执行的任务（非阻塞）
     */
    public TrafficTask pollTask() {
        lock.writeLock().lock();
        try {
            TrafficTask task = taskQueue.poll();
            if (task != null) {
                task.setStatus(TrafficTask.TaskStatus.RUNNING);
                currentCaseId.set(task.getCaseId());
                log.info("Polled task from queue: taskId={}, caseId={}",
                        task.getTaskId(), task.getCaseId());
            }
            return task;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 获取下一个待执行的任务（阻塞）
     */
    public TrafficTask takeTask() throws InterruptedException {
        TrafficTask task = taskQueue.take();
        lock.writeLock().lock();
        try {
            task.setStatus(TrafficTask.TaskStatus.RUNNING);
            currentCaseId.set(task.getCaseId());
            log.info("Took task from queue: taskId={}, caseId={}",
                    task.getTaskId(), task.getCaseId());
            return task;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 完成任务
     */
    public void completeTask(Long taskId, boolean success) {
        lock.writeLock().lock();
        try {
            TrafficTask task = taskMap.get(taskId);
            if (task != null) {
                if (success) {
                    task.setStatus(TrafficTask.TaskStatus.SUCCESS);
                    taskMap.remove(taskId);
                    previousCaseId.set(task.getCaseId());
                    log.info("Task completed successfully: taskId={}, caseId={}",
                            taskId, task.getCaseId());
                } else {
                    task.setStatus(TrafficTask.TaskStatus.FAILED);
                    if (task.canRetry()) {
                        task.incrementRetry();
                        taskQueue.offer(task);
                        log.info("Task failed, retry scheduled: taskId={}, retryCount={}",
                                taskId, task.getRetryCount());
                    } else {
                        taskMap.remove(taskId);
                        log.warn("Task failed permanently: taskId={}, maxRetries exceeded", taskId);
                    }
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 获取队列中的积压任务数量
     */
    public int getBacklogCount() {
        lock.readLock().lock();
        try {
            return taskQueue.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取待执行的任务ID列表（支持分页）
     */
    public List<Long> getTaskIds(int pageSize) {
        lock.readLock().lock();
        try {
            return taskQueue.stream()
                    .filter(task -> task.getStatus() == TrafficTask.TaskStatus.PENDING
                            || task.getStatus() == TrafficTask.TaskStatus.RETRYING)
                    .limit(pageSize)
                    .map(TrafficTask::getTaskId)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取待执行的case数量
     */
    public int getPendingCaseCount() {
        lock.readLock().lock();
        try {
            return (int) taskQueue.stream()
                    .filter(task -> task.getStatus() == TrafficTask.TaskStatus.PENDING
                            || task.getStatus() == TrafficTask.TaskStatus.RETRYING)
                    .map(TrafficTask::getCaseId)
                    .distinct()
                    .count();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取下一个待执行的case ID
     */
    public int getNextCaseId() {
        lock.readLock().lock();
        try {
            return taskQueue.stream()
                    .filter(task -> task.getStatus() == TrafficTask.TaskStatus.PENDING
                            || task.getStatus() == TrafficTask.TaskStatus.RETRYING)
                    .mapToInt(TrafficTask::getCaseId)
                    .min()
                    .orElse(nextCaseId.get());
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 获取当前执行的case ID
     */
    public int getCurrentCaseId() {
        return currentCaseId.get();
    }

    /**
     * 获取上一个完成的case ID
     */
    public int getPreviousCaseId() {
        return previousCaseId.get();
    }

    /**
     * 清空队列
     */
    public void clear() {
        lock.writeLock().lock();
        try {
            taskQueue.clear();
            taskMap.clear();
            log.info("Queue cleared");
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 获取队列状态信息
     */
    public QueueStats getQueueStats() {
        lock.readLock().lock();
        try {
            QueueStats stats = new QueueStats();
            stats.setTotalTasks(taskMap.size());
            stats.setPendingTasks(getBacklogCount());
            stats.setCurrentCaseId(getCurrentCaseId());
            stats.setPreviousCaseId(getPreviousCaseId());
            stats.setNextCaseId(getNextCaseId());
            stats.setPendingCaseCount(getPendingCaseCount());
            return stats;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 队列统计信息
     */
    @lombok.Data
    public static class QueueStats {
        private int totalTasks;
        private int pendingTasks;
        private int currentCaseId;
        private int previousCaseId;
        private int nextCaseId;
        private int pendingCaseCount;
    }
}
