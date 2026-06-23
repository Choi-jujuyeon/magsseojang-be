package com.ssafy.msjbe.flow.dto.common;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuestionDraft {

    private String text;

    private List<String> optionSourceIds;

    private List<String> answerOptions;

    private boolean sessionComplete;
}