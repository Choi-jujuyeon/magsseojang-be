package com.ssafy.msjbe.flow.dto;

import java.util.List;

public class FlowQuestionRequest {
    private String dumpText;
    private List<SegmentDto> segments;
    private List<QADto> previousQA;
    private int round;
}
