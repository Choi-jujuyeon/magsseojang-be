package com.ssafy.msjbe.flow.mapper;

import com.ssafy.msjbe.flow.domain.Flow;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FlowMapper {
    void insert(Flow flow);

    Flow findById(Long id);
    void deleteById(Long id);
    void update(Flow flow);
}
