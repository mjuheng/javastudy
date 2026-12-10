package com.huangch.rocketmq;

import org.apache.rocketmq.client.consumer.DefaultLitePullConsumer;
import org.apache.rocketmq.common.consumer.ConsumeFromWhere;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.common.message.MessageQueue;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** 参数：[Topic] [消费组] [拉取批量大小]，实际返回条数以 Broker 为准。 */
public class BatchMessageConsumerDemo {

    public static void main(String[] args) throws Exception {
        String topic = args.length > 0 ? args[0] : RocketMqDemoConfig.BATCH_TOPIC;
        String group = args.length > 1 ? args[1] : "study-batch-consumer";
        int batchSize = args.length > 2 ? Integer.parseInt(args[2]) : 16;
        if (batchSize < 1 || batchSize > 1024) {
            throw new IllegalArgumentException("batchSize 必须在 1 到 1024 之间");
        }

        DefaultLitePullConsumer consumer = new DefaultLitePullConsumer(group);
        consumer.setNamesrvAddr(RocketMqDemoConfig.namesrvAddr());
        consumer.setAutoCommit(false);
        consumer.setPullBatchSize(batchSize);
        consumer.setPollTimeoutMillis(1000);
        consumer.setConsumeFromWhere(ConsumeFromWhere.CONSUME_FROM_FIRST_OFFSET);
        consumer.subscribe(topic, "*");
        AtomicBoolean running = new AtomicBoolean(true);
        Thread mainThread = Thread.currentThread();
        Thread shutdownHook = new Thread(() -> {
            running.set(false);
            mainThread.interrupt();
            consumer.shutdown();
        }, "rocketmq-demo-shutdown");

        try {
            consumer.start();
            Runtime.getRuntime().addShutdownHook(shutdownHook);
            System.out.printf("批量读取已启动：topic=%s, group=%s, batchSize=%d%n", topic, group, batchSize);
            while (running.get() && !Thread.currentThread().isInterrupted()) {
                // 处理失败直接退出，不继续 poll，防止后续提交越过失败的消息。
                consumeOnce(consumer, BatchMessageConsumerDemo::printBatch);
            }
        } finally {
            consumer.shutdown();
        }
    }

    static int consumeOnce(DefaultLitePullConsumer consumer, Consumer<List<MessageExt>> handler) {
        List<MessageExt> messages = consumer.poll();
        if (messages.isEmpty()) {
            return 0;
        }
        handler.accept(messages);

        Map<MessageQueue, Long> offsets = new HashMap<>();
        for (MessageExt message : messages) {
            MessageQueue queue = new MessageQueue(message.getTopic(), message.getBrokerName(), message.getQueueId());
            offsets.merge(queue, message.getQueueOffset() + 1, Math::max);
        }
        consumer.commit(offsets, true);
        return messages.size();
    }

    private static void printBatch(List<MessageExt> messages) {
        System.out.printf("本次读取 %d 条消息%n", messages.size());
        for (MessageExt message : messages) {
            // 实际业务应以业务唯一键做幂等；失败时整批可能再次读取。
            System.out.printf("topic=%s, key=%s, queue=%d, offset=%d, elapsedMs=%d, body=%s%n",
                    message.getTopic(), message.getKeys(), message.getQueueId(), message.getQueueOffset(),
                    System.currentTimeMillis() - message.getBornTimestamp(),
                    new String(message.getBody(), StandardCharsets.UTF_8));
        }
    }
}
