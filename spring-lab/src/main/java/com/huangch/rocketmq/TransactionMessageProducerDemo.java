package com.huangch.rocketmq;

import org.apache.rocketmq.client.producer.TransactionMQProducer;
import org.apache.rocketmq.client.producer.TransactionSendResult;
import org.apache.rocketmq.common.message.Message;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

/** 参数可指定 COMMIT、ROLLBACK、CHECK_COMMIT、CHECK_ROLLBACK，默认依次演示全部场景。 */
public class TransactionMessageProducerDemo {

    public static void main(String[] args) throws Exception {
        DemoTransactionListener.Scenario[] scenarios = args.length == 0
                ? DemoTransactionListener.Scenario.values()
                : new DemoTransactionListener.Scenario[]{DemoTransactionListener.Scenario.valueOf(args[0].toUpperCase(Locale.ROOT))};
        TransactionMQProducer producer = new TransactionMQProducer("study-transaction-producer");
        producer.setNamesrvAddr(RocketMqDemoConfig.namesrvAddr());
        producer.setRetryTimesWhenSendFailed(0);
        producer.setTransactionListener(new DemoTransactionListener());
        try {
            producer.start();
            Runtime.getRuntime().addShutdownHook(new Thread(producer::shutdown, "rocketmq-transaction-shutdown"));
            for (DemoTransactionListener.Scenario scenario : scenarios) {
                String businessKey = UUID.randomUUID().toString();
                Message message = new Message(RocketMqDemoConfig.TRANSACTION_TOPIC, "transaction", businessKey,
                        ("订单事务-" + scenario).getBytes(StandardCharsets.UTF_8));
                TransactionSendResult result = producer.sendMessageInTransaction(message, scenario);
                RocketMqDemoConfig.requireSendOk(result);
                System.out.printf("scenario=%s, key=%s, localTransactionState=%s%n",
                        scenario, businessKey, result.getLocalTransactionState());
            }
            System.out.println("保持生产者在线以接收 Broker 回查，观察完成后按 Ctrl+C 退出。");
            new CountDownLatch(1).await();
        } finally {
            producer.shutdown();
        }
    }
}
