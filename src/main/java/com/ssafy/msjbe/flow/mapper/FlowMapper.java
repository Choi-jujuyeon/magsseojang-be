package com.ssafy.msjbe.flow.mapper;

import com.ssafy.msjbe.flow.domain.Flow;
import com.ssafy.msjbe.flow.dto.condition.FlowListCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FlowMapper {
    void insert(Flow flow);

    Flow findById(Long id);
    void deleteById(Long id);
    void update(Flow flow);

    List<Flow> findByCondition(FlowListCondition condition);
    long countByCondition(FlowListCondition condition);

    /**
     * 부적 아이콘 노출용. {userId}(친구)가 "오늘" 완성한 리포트 중,
     * {senderId}(나)가 아직 부적을 보내지 않은 가장 최근 리포트 id. 없으면 null.
     */
    Long findTodayPendingReportId(@Param("userId") Long userId, @Param("senderId") Long senderId);
}
