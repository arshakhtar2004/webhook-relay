package com.example.restservice;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class CustomerWebhook {

    private final RestClient restClient = RestClient.create();

    @PostMapping("/Delivered")
    public StageResult delivered(@RequestParam(defaultValue = "Delivery") String content,
                                 @RequestParam(defaultValue = "4000") int id) {
        CustomerClient out = new CustomerClient(content, id + 1);

        StageResult feedbackReply = forwardToFeedback(out);

        return new StageResult("Customer", out.content(), out.id(), feedbackReply);
    }

    StageResult forwardToFeedback(CustomerClient out) {
        StageResult reply = restClient.post()
                .uri("http://localhost:8080/feedback?id=" + out.id() + "&content=" + out.content())
                .retrieve()
                .body(StageResult.class);
        return reply;
    }
}
