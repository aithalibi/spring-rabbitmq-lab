package com.oussama.rabbitmicro;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MessageController {

    private final MessageListener messageListener;

    public MessageController(MessageListener messageListener) {
        this.messageListener = messageListener;
    }

    @GetMapping("/messages")
    public List<CustomMessage> getReceivedMessages() {
        return messageListener.getReceivedMessages();
    }
}
