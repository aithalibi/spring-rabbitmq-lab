package com.yassmine.rabbitmicro;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class MessageListener {

    private final List<CustomMessage> receivedMessages = new CopyOnWriteArrayList<>();

    @RabbitListener(queues = MQConfig.QUEUE)
    public void listener(CustomMessage message) {
        System.out.println(message);
        receivedMessages.add(message);
    }

    public List<CustomMessage> getReceivedMessages() {
        return receivedMessages;
    }
}