package com.example.examen.mappers;

import com.example.examen.dto.EstudianteDTO;
import com.example.examen.entity.Estudiante;
import com.example.examen.mappers.base.BaseMappers;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {NotaMapper.class})
public interface EstudianteMapper extends BaseMappers<Estudiante, EstudianteDTO> {
    @Mapping(source = "notas", target = "notas")
    EstudianteDTO toDTO(Estudiante estudiante);

    @InheritInverseConfiguration
    Estudiante toEntity(EstudianteDTO estudianteDTO);
}
