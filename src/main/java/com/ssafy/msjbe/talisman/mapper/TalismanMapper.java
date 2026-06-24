package com.ssafy.msjbe.talisman.mapper;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.msjbe.talisman.domain.Talisman;
import com.ssafy.msjbe.talisman.dto.TalismanResponse;

/** talismans 테이블 접근 계층. 실제 SQL은 TalismanMapper.xml. */
@Mapper
public interface TalismanMapper {

    /** 부적 저장. 생성된 id가 talisman.id 에 채워진다. */
    void insert(Talisman talisman);

    /** 같은 (보낸이, 리포트) 조합으로 이미 보냈는지 개수로 확인(중복 방지). */
    int countBySenderAndRecord(@Param("senderId") Long senderId, @Param("recordId") Long recordId);

    /** 내가 받은 부적 전체(부적북). 최신순. */
    List<TalismanResponse> findReceived(Long meId);

    /** 내가 받은 안 읽은 부적. 최신순. */
    List<TalismanResponse> findUnread(Long meId);

    /** 내가 받은 안 읽은 부적 개수. */
    long countUnread(Long meId);

    /** id로 부적 1건(읽음 처리 시 본인 확인용). */
    Talisman findById(Long id);

    /** 읽음 처리. */
    void markAsRead(Long id);

    /** 내가 그 날 받은 부적을 모두 읽음 처리(부적북은 하루 1칸이라 날짜 단위로 읽음). */
    int markReceivedDayAsRead(@Param("meId") Long meId, @Param("date") LocalDate date);
}
