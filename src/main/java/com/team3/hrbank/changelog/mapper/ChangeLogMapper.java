package com.team3.hrbank.changelog.mapper;

import com.team3.hrbank.changelog.dto.response.ChangeLogDto;
import com.team3.hrbank.changelog.entity.ChangeLog;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChangeLogMapper {

    // 엔티티의 createdAt(이력이 생긴 시각)을 응답의 at으로 옮긴다
    @Mapping(source = "createdAt", target = "at")
    ChangeLogDto toDto(ChangeLog changeLog);

    // 서버 시간대 기준 LocalDateTime을 Instant로 바꿔서, 응답에 시간대(Z)가 붙게 한다
    default Instant toInstant(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.atZone(ZoneId.systemDefault()).toInstant();
    }
}
