package com.huangch.rocketmq;

import org.apache.rocketmq.client.producer.LocalTransactionState;
import org.apache.rocketmq.client.producer.TransactionListener;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.common.message.MessageExt;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 用本地状态模拟业务事务结果，Broker 回查时查询该结果。 */
public class DemoTransactionListener implements TransactionListener {

    public enum Scenario {
        COMMIT, ROLLBACK, CHECK_COMMIT, CHECK_ROLLBACK
    }

    // shortcut: 内存仅用于单进程演示，接入真实业务时换成和业务操作同一事务提交的持久化记录。
    private final Map<String, LocalTransactionState> localTransactions = new ConcurrentHashMap<>();

    @Override
    public LocalTransactionState executeLocalTransaction(Message message, Object arg) {
        if (!(arg instanceof Scenario scenario) || message.getKeys() == null || message.getKeys().isBlank()) {
            return LocalTransactionState.ROLLBACK_MESSAGE;
        }

        LocalTransactionState finalState = switch (scenario) {
            case COMMIT, CHECK_COMMIT -> LocalTransactionState.COMMIT_MESSAGE;
            case ROLLBACK, CHECK_ROLLBACK -> LocalTransactionState.ROLLBACK_MESSAGE;
        };
        // 这里代表本地业务事务已结束；不是通过 @Transactional 自动控制 RocketMQ 消息。
        localTransactions.put(message.getKeys(), finalState);
        boolean waitForCheck = scenario == Scenario.CHECK_COMMIT || scenario == Scenario.CHECK_ROLLBACK;
        LocalTransactionState reply = waitForCheck ? LocalTransactionState.UNKNOW : finalState;
        System.out.printf("本地事务：key=%s, result=%s, reply=%s%n", message.getKeys(), finalState, reply);
        return reply;
    }

    @Override
    public LocalTransactionState checkLocalTransaction(MessageExt message) {
        String key = message.getKeys();
        LocalTransactionState state = key == null ? LocalTransactionState.UNKNOW
                : localTransactions.getOrDefault(key, LocalTransactionState.UNKNOW);
        System.out.printf("Broker 回查：key=%s, result=%s%n", key, state);
        return state;
    }
}
