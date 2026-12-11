package com.team3.hrbank.backup.mapper;

import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.backup.entity.Backup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BackupMapper {

    // Backup 엔티티는 FileMetadata 객체를 참조하지만,
    // BackupDto는 파일의 ID만 필요하기 때문에 명시적으로 매핑
    //file이 null이라면 MapStruct가 자동으로 fileId를 null로 처리함
    @Mapping(source = "file.id", target = "fileId")
    BackupDto toDto(Backup backup);
}
