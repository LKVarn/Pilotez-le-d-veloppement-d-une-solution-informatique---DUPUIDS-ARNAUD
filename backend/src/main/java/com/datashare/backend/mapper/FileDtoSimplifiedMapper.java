package com.datashare.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.datashare.backend.dto.FileDTOSimplified;
import com.datashare.backend.entities.File;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface FileDtoSimplifiedMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "created_at", ignore = true)
    @Mapping(target = "updated_at", ignore = true)
    @Mapping(target = "fileToken", ignore = true)
    @Mapping(target = "owner", ignore = true)
    File toEntity(FileDTOSimplified fileDTOSimplified);

}