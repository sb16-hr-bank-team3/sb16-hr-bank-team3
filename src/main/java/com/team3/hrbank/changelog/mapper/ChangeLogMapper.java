package com.team3.hrbank.changelog.mapper;

import com.team3.hrbank.changelog.dto.response.ChangeLogDetailDto;
import com.team3.hrbank.changelog.dto.response.ChangeLogDto;
import com.team3.hrbank.changelog.dto.response.DiffDto;
import com.team3.hrbank.changelog.entity.ChangeLog;
import com.team3.hrbank.changelog.entity.ChangeLogDiff;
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

    // 상세 조회용: 직원이 삭제돼 employee가 null이어도 이름·이미지만 null로 나온다
    @Mapping(source = "createdAt", target = "at")
    @Mapping(source = "employee.name", target = "employeeName")
    @Mapping(source = "employee.profileImage.id", target = "profileImageId")
    ChangeLogDetailDto toDetailDto(ChangeLog changeLog);

    // 엔티티의 beforeValue/afterValue를 응답의 before/after로 옮긴다
    @Mapping(source = "beforeValue", target = "before")
    @Mapping(source = "afterValue", target = "after")
    DiffDto toDiffDto(ChangeLogDiff diff);

    // 서버 시간대 기준 LocalDateTime을 Instant로 바꿔서, 응답에 시간대(Z)가 붙게 한다
    default Instant toInstant(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.atZone(ZoneId.systemDefault()).toInstant();
    }
}
