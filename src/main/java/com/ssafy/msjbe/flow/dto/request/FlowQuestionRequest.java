package com.ssafy.msjbe.flow.dto.request;

import com.ssafy.msjbe.flow.dto.common.QADto;
import com.ssafy.msjbe.flow.dto.common.SegmentDto;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class FlowQuestionRequest {
    private String dumpText;
    private List<SegmentDto> segments;
    private List<QADto> previousQA;
    private int round;
}
