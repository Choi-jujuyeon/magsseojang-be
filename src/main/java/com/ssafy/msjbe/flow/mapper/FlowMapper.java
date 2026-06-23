package com.ssafy.msjbe.flow.mapper;

import com.ssafy.msjbe.flow.domain.Flow;
import com.ssafy.msjbe.flow.dto.condition.FlowListCondition;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FlowMapper {
    void insert(Flow flow);

    Flow findById(Long id);
    void deleteById(Long id);
    void update(Flow flow);

    List<Flow> findByCondition(FlowListCondition condition);
    long countByCondition(FlowListCondition condition);


}
