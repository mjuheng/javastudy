package com.huangch.rocketmq;

import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;

final class RocketMqDemoConfig {

    static final String BATCH_TOPIC = "StudyBatchTopic";
    static final String TRANSACTION_TOPIC = "StudyTransactionTopic";
    static final String DELAY_TOPIC = "StudyDelayTopic";

    private RocketMqDemoConfig() {
    }

    static String namesrvAddr() {
        String address = System.getenv("ROCKETMQ_NAMESRV_ADDR");
        return address == null || address.isBlank() ? "127.0.0.1:9876" : address.trim();
    }

    static void requireSendOk(SendResult result) {
        if (result == null || result.getSendStatus() != SendStatus.SEND_OK) {
            throw new IllegalStateException("发送结果未确认成功，请先查询消息状态，不要直接重发：" + result);
        }
        System.out.println(result);
    }
}
