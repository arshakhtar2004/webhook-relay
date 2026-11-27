package com.example.restservice;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FeedbackWebhook {

    @PostMapping("/feedback")
    public StageResult feedback(@RequestParam(defaultValue = "Customer") String content,
                                @RequestParam(defaultValue = "5000") int id) {
        FeedbackClient out = new FeedbackClient(content, id);
        return new StageResult("Feedback", out.content(), out.id(), null);
    }
}
