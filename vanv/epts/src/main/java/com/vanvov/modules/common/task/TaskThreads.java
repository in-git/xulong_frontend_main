package com.vanvov.modules.common.task;

import com.vanvov.common.utils.spring.SpringUtils;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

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
        //noinspection unchecked
        consumers = new LinkedList[num];
        // 执行状态
        idle = new boolean[num];
    }

    public void execute(int thr, Consumer<?> consumer) {
        synchronized (this) {
            LinkedList<Consumer<?>> linkedList = consumers[thr];
            if (linkedList == null) {
                linkedList = new LinkedList<>();
            }
            linkedList.add(consumer);
            consumers[thr] = linkedList;
        }
        if (!idle[thr]) {
            idle[thr] = true;
            // 空闲状态唤醒线程
            try {
                lock.lock();
                Condition condition = conditions[thr];
                condition.signal();
            } finally {
                lock.unlock();
            }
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
            // 线程池
            ThreadPoolTaskExecutor ioTaskExecutor = SpringUtils.getBean("ioTaskExecutor");
            ioTaskExecutor.execute(new Thread(() -> {
                while (state) {
                    try {
                        lock.lock();
                        Condition condition = conditions[index];
                        condition.await();
                        // 线程唤醒
                        LinkedList<Consumer<?>> linkedList = consumers[index];
                        while (!linkedList.isEmpty()) {
                            linkedList.pop().accept(null);
                            linkedList = consumers[index];
                        }
                    } catch (InterruptedException ignored) {
                    } finally {
                        idle[index] = false;
                        lock.unlock();
                    }
                }
            }, "executor-thread-io-" + (i + 1)));
        }
    }
}
