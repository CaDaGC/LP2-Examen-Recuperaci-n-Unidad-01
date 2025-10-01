package com.example.examen.mappers;

import com.example.examen.dto.NotaDTO;
import com.example.examen.entity.Nota;
import com.example.examen.mappers.base.BaseMappers;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotaMapper extends BaseMappers<Nota, NotaDTO> {
    @Mapping(source = "estudiante.id", target = "estudianteId")
    @Mapping(source = "materia.id", target = "materiaId")
    NotaDTO toDTO(Nota nota);

    @InheritInverseConfiguration
    Nota toEntity(NotaDTO notaDTO);
}
