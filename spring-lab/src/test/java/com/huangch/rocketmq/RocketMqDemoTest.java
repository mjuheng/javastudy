package com.huangch.rocketmq;

import org.apache.rocketmq.client.consumer.DefaultLitePullConsumer;
import org.apache.rocketmq.client.producer.LocalTransactionState;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.common.message.MessageQueue;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RocketMqDemoTest {

    @Test
    void emptyPollDoesNotHandleOrCommit() {
        DefaultLitePullConsumer consumer = mock(DefaultLitePullConsumer.class);
        when(consumer.poll()).thenReturn(List.of());

        assertEquals(0, BatchMessageConsumerDemo.consumeOnce(consumer,
                messages -> fail("空批次不应调用业务处理器")));

        verify(consumer).poll();
        verifyNoMoreInteractions(consumer);
    }

    @Test
    @SuppressWarnings("unchecked")
    void commitsNextOffsetForEachQueueOnlyAfterWholeBatchSucceeds() {
        DefaultLitePullConsumer consumer = mock(DefaultLitePullConsumer.class);
        Consumer<List<MessageExt>> handler = mock(Consumer.class);
        List<MessageExt> messages = List.of(message("broker-a", 0, 8), message("broker-a", 0, 6),
                message("broker-a", 1, 2), message("broker-b", 0, 4));
        when(consumer.poll()).thenReturn(messages);

        assertEquals(4, BatchMessageConsumerDemo.consumeOnce(consumer, handler));

        InOrder order = inOrder(consumer, handler);
        order.verify(consumer).poll();
        order.verify(handler).accept(messages);
        order.verify(consumer).commit(Map.of(
                new MessageQueue(RocketMqDemoConfig.BATCH_TOPIC, "broker-a", 0), 9L,
                new MessageQueue(RocketMqDemoConfig.BATCH_TOPIC, "broker-a", 1), 3L,
                new MessageQueue(RocketMqDemoConfig.BATCH_TOPIC, "broker-b", 0), 5L), true);
        verifyNoMoreInteractions(consumer, handler);
    }

    @Test
    void handlerFailureDoesNotCommitAndPropagatesToStopPolling() {
        DefaultLitePullConsumer consumer = mock(DefaultLitePullConsumer.class);
        when(consumer.poll()).thenReturn(List.of(message("broker-a", 0, 1)));
        IllegalStateException failure = new IllegalStateException("模拟业务失败");

        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> BatchMessageConsumerDemo.consumeOnce(consumer, messages -> { throw failure; })));

        verify(consumer).poll();
        verifyNoMoreInteractions(consumer);
    }

    @Test
    void directTransactionScenariosReturnFinalState() {
        DemoTransactionListener listener = new DemoTransactionListener();
        assertEquals(LocalTransactionState.COMMIT_MESSAGE,
                listener.executeLocalTransaction(transaction("commit"), DemoTransactionListener.Scenario.COMMIT));
        assertEquals(LocalTransactionState.ROLLBACK_MESSAGE,
                listener.executeLocalTransaction(transaction("rollback"), DemoTransactionListener.Scenario.ROLLBACK));
    }

    @Test
    void unknownResponseCanBeCheckedAgainstLocalTransactionRecord() {
        DemoTransactionListener listener = new DemoTransactionListener();
        MessageExt commit = transaction("check-commit");
        MessageExt rollback = transaction("check-rollback");

        assertEquals(LocalTransactionState.UNKNOW,
                listener.executeLocalTransaction(commit, DemoTransactionListener.Scenario.CHECK_COMMIT));
        assertEquals(LocalTransactionState.UNKNOW,
                listener.executeLocalTransaction(rollback, DemoTransactionListener.Scenario.CHECK_ROLLBACK));
        assertEquals(LocalTransactionState.COMMIT_MESSAGE, listener.checkLocalTransaction(commit));
        assertEquals(LocalTransactionState.ROLLBACK_MESSAGE, listener.checkLocalTransaction(rollback));
    }

    @Test
    void missingTransactionRecordStaysUnknown() {
        DemoTransactionListener listener = new DemoTransactionListener();
        assertEquals(LocalTransactionState.UNKNOW, listener.checkLocalTransaction(transaction("missing")));
        assertEquals(LocalTransactionState.UNKNOW, listener.checkLocalTransaction(new MessageExt()));
    }

    @Test
    void invalidLocalTransactionInputRollsBack() {
        DemoTransactionListener listener = new DemoTransactionListener();
        assertEquals(LocalTransactionState.ROLLBACK_MESSAGE,
                listener.executeLocalTransaction(transaction("invalid"), null));
        assertEquals(LocalTransactionState.ROLLBACK_MESSAGE,
                listener.executeLocalTransaction(transaction("invalid"), "COMMIT"));
        assertEquals(LocalTransactionState.ROLLBACK_MESSAGE,
                listener.executeLocalTransaction(new MessageExt(), DemoTransactionListener.Scenario.COMMIT));
        assertEquals(LocalTransactionState.ROLLBACK_MESSAGE,
                listener.executeLocalTransaction(transaction(" "), DemoTransactionListener.Scenario.COMMIT));
    }

    @Test
    void delayMessageCarriesLevelTopicAndBusinessKey() {
        for (int level : new int[]{1, 3, 18}) {
            Message message = DelayMessageProducerDemo.createMessage(level);
            assertEquals(level, message.getDelayTimeLevel());
            assertEquals(RocketMqDemoConfig.DELAY_TOPIC, message.getTopic());
            assertEquals("delay", message.getTags());
            assertFalse(message.getKeys().isBlank());
            assertEquals("订单超时检查", new String(message.getBody(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void rejectsUnsupportedDelayLevels() {
        for (int level : new int[]{-1, 0, 19}) {
            assertThrows(IllegalArgumentException.class, () -> DelayMessageProducerDemo.createMessage(level));
        }
    }

    @Test
    void acceptsOnlyConfirmedSuccessfulSendResults() {
        assertThrows(IllegalStateException.class, () -> RocketMqDemoConfig.requireSendOk(null));
        for (SendStatus status : SendStatus.values()) {
            SendResult result = new SendResult();
            result.setSendStatus(status);
            if (status == SendStatus.SEND_OK) {
                assertDoesNotThrow(() -> RocketMqDemoConfig.requireSendOk(result));
            } else {
                assertThrows(IllegalStateException.class, () -> RocketMqDemoConfig.requireSendOk(result));
            }
        }
    }

    private static MessageExt message(String broker, int queueId, long offset) {
        MessageExt message = new MessageExt();
        message.setTopic(RocketMqDemoConfig.BATCH_TOPIC);
        message.setBrokerName(broker);
        message.setQueueId(queueId);
        message.setQueueOffset(offset);
        return message;
    }

    private static MessageExt transaction(String key) {
        MessageExt message = new MessageExt();
        message.setKeys(key);
        return message;
    }
}
