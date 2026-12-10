package com.huangch.rocketmq;

import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.common.message.Message;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** 参数：[延迟等级]，默认等级 3；默认 Broker 配置对应约 10 秒。 */
public class DelayMessageProducerDemo {

    public static void main(String[] args) throws Exception {
        int delayLevel = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        Message message = createMessage(delayLevel);
        DefaultMQProducer producer = new DefaultMQProducer("study-delay-producer");
        producer.setNamesrvAddr(RocketMqDemoConfig.namesrvAddr());
        producer.setRetryTimesWhenSendFailed(0);
        try {
            producer.start();
            RocketMqDemoConfig.requireSendOk(producer.send(message));
            System.out.printf("延迟消息已发送：key=%s, delayLevel=%d%n", message.getKeys(), delayLevel);
        } finally {
            producer.shutdown();
        }
    }

    static Message createMessage(int delayLevel) {
        if (delayLevel < 1 || delayLevel > 18) {
            throw new IllegalArgumentException("延迟等级必须在 1 到 18 之间，具体时长以 Broker 配置为准");
        }
        Message message = new Message(RocketMqDemoConfig.DELAY_TOPIC, "delay", UUID.randomUUID().toString(),
                "订单超时检查".getBytes(StandardCharsets.UTF_8));
        message.setDelayTimeLevel(delayLevel);
        return message;
    }
}
