package com.datashare.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.datashare.backend.dto.FileDTO;
import com.datashare.backend.entities.;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolice.ERROR)
public interface FileDtoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "created_at", ignore = true)
    @Mapping(target = "updated_at", ignore = true)
    Student toEntity(StudentDTO studentDTO);

}