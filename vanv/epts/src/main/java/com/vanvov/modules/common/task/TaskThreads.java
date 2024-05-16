package com.vanvov.modules.common.task;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/5/14
 */
@Slf4j
public final class TaskThreads {
    /**
     * 线程运行状态
     */
    private volatile boolean state;
    /**
     * 线程运行状态
     */
    private final boolean[] idle;
    /**
     * 线程数量
     */
    @Getter
    private final int num;
    private final Lock lock = new ReentrantLock();
    private final Condition[] conditions;
    /**
     * 线程任务参数
     */
    private final LinkedList<Consumer<?>>[] consumers;

    public TaskThreads(int coreNum) {
        this.state = true;
        this.num = coreNum <= 0 ? 1 : coreNum;
        conditions = new Condition[num];
        idle = new boolean[num];
        //noinspection unchecked
        consumers = new LinkedList[num];
    }

    public void execute(int thr, Consumer<?> consumer) {
        LinkedList<Consumer<?>> linkedList = consumers[thr];
        if (linkedList == null) {
            linkedList = new LinkedList<>();
        }
        linkedList.add(consumer);
        consumers[thr] = linkedList;

        // 空闲状态唤醒线程
        try {
            //idle[thr] = true;
            lock.lock();
            Condition condition = conditions[thr];
            condition.signal();
        } finally {
            lock.unlock();
        }
    }

    public void stop() {
        this.state = false;
        try {
            lock.lock();
            conditions[0].signalAll();
        } finally {
            lock.unlock();
        }
    }

    public void init() {
        for (int i = 0; i < num; i++) {
            // 同步监视器
            conditions[i] = lock.newCondition();
            int index = i;
            new Thread(() -> {
                while (state) {
                    try {
                        lock.lock();
                        Condition condition = conditions[index];
                        condition.await();
                        // 线程唤醒
                        LinkedList<Consumer<?>> linkedList = consumers[index];
                        while (!linkedList.isEmpty()) {
                            linkedList.pop().accept(null);
                        }
                        /*do {
                            LinkedList<Consumer<?>> linkedList = consumers[index];
                            if (linkedList.isEmpty()) continue;
                            linkedList.pop().accept(null);
                        } while (!consumers[index].isEmpty());*/
                    } catch (InterruptedException e) {
                        log.error("TASK ERROR", e);
                    } finally {
                        lock.unlock();
                        idle[index] = false;
                    }
                }
            }, "executor-thread-io-" + (i + 1)).start();
        }
    }
}
