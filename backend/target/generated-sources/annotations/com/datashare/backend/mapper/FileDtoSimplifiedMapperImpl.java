package com.datashare.backend.mapper;

import com.datashare.backend.dto.FileDTOSimplified;
import com.datashare.backend.entities.File;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-21T19:11:53+0100",
    comments = "version: 1.6.3, compiler: Eclipse JDT (IDE) 3.46.100.v20260826-1225, environment: Java 25.0.4.1 (Eclipse Adoptium)"
)
@Component
public class FileDtoSimplifiedMapperImpl implements FileDtoSimplifiedMapper {

    @Override
    public File toEntity(FileDTOSimplified fileDTOSimplified) {
        if ( fileDTOSimplified == null ) {
            return null;
        }

        File file = new File();

        file.setExpirationDelay( fileDTOSimplified.expirationDelay() );
        file.setName( fileDTOSimplified.name() );
        file.setPassword( fileDTOSimplified.password() );
        Set<String> set = fileDTOSimplified.tags();
        if ( set != null ) {
            file.setTags( new LinkedHashSet<String>( set ) );
        }

        return file;
    }
}
