package com.team3.hrbank.changelog.mapper;

import com.team3.hrbank.changelog.dto.response.ChangeLogDto;
import com.team3.hrbank.changelog.entity.ChangeLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChangeLogMapper {

    // 엔티티의 createdAt(이력이 생긴 시각)을 응답의 at으로 옮긴다
    @Mapping(source = "createdAt", target = "at")
    ChangeLogDto toDto(ChangeLog changeLog);
}
