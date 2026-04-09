package com.trainsphere.controller;

import com.trainsphere.entity.Feedback;
import com.trainsphere.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;

    @PostMapping
    public Feedback addFeedback(@RequestBody Feedback feedback){
        return feedbackRepository.save(feedback);
    }
}