package com.sweettest2.airesumeplatform.agent.context;

import lombok.Data;

import java.util.List;

@Data
public class GeneratedQuestion {
    private String questionId;
    private String question;
    private String type;
    private String difficulty;
    private List<String> expectedPoints;
    private String followUp;
}
