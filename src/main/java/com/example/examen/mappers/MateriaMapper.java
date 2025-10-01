package com.example.examen.mappers;

import com.example.examen.dto.MateriaDTO;
import com.example.examen.entity.Materia;
import com.example.examen.mappers.base.BaseMappers;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MateriaMapper extends BaseMappers<Materia, MateriaDTO> {
}
