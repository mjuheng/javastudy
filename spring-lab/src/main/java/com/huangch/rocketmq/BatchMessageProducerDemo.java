package com.huangch.rocketmq;

import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.common.message.Message;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** 发送同一个 Topic 的一批普通消息，供批量读取示例消费。 */
public class BatchMessageProducerDemo {

    public static void main(String[] args) throws Exception {
        DefaultMQProducer producer = new DefaultMQProducer("study-batch-producer");
        producer.setNamesrvAddr(RocketMqDemoConfig.namesrvAddr());
        producer.setRetryTimesWhenSendFailed(0);
        try {
            producer.start();
            String batchId = UUID.randomUUID().toString();
            List<Message> messages = new ArrayList<>();
            for (int i = 0; i < 32; i++) {
                messages.add(new Message(RocketMqDemoConfig.BATCH_TOPIC, "batch", batchId + "-" + i,
                        ("批量消息-" + i).getBytes(StandardCharsets.UTF_8)));
            }
            RocketMqDemoConfig.requireSendOk(producer.send(messages));
            System.out.printf("已发送 %d 条消息，batchId=%s%n", messages.size(), batchId);
        } finally {
            producer.shutdown();
        }
    }
}
