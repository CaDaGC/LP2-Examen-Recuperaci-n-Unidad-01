package com.example.examen.service.impl;

import com.example.examen.controller.exceptions.ResourceNotFoundException;
import com.example.examen.controller.exceptions.ResourceValidationException;
import com.example.examen.dto.EstudianteDTO;
import com.example.examen.dto.NotaDTO;
import com.example.examen.entity.*;
import com.example.examen.mappers.EstudianteMapper;
import com.example.examen.repository.*;
import com.example.examen.service.service.EstudianteService;
import jakarta.transaction.Transactional;
import org.hibernate.service.spi.ServiceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EstudianteServiceImpl implements EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final EstudianteMapper estudianteMapper;
    private final NotaRepository notaRepository;
    private final MateriaRepository materiaRepository;

    public EstudianteServiceImpl(EstudianteRepository estudianteRepository, EstudianteMapper estudianteMapper, NotaRepository notaRepository, MateriaRepository materiaRepository) {
        this.estudianteRepository = estudianteRepository;
        this.estudianteMapper = estudianteMapper;
        this.notaRepository = notaRepository;
        this.materiaRepository = materiaRepository;
    }

    @Transactional
    @Override
    public EstudianteDTO create(EstudianteDTO estudianteDTO) throws ServiceException {
        if( estudianteDTO == null ) {
            throw new IllegalArgumentException("El estudiante no puede ser nulo.");
        }

        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(estudianteDTO.getNombre());
        estudiante.setApellido(estudianteDTO.getApellido());
        estudiante.setDireccion(estudianteDTO.getDireccion());
        estudiante.setTelefono(estudianteDTO.getTelefono());


        List<Nota> notas = new ArrayList<>();
        for (NotaDTO p : estudianteDTO.getNotas()) {
            if (p.getMateriaId() == null) {
                throw new ResourceValidationException("El estudiante debe tener 1 materia");
            }
            Materia materia = materiaRepository.findById(p.getMateriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Materia no encontrado con ID: " + p.getMateriaId()));

            Nota nota = new Nota();
            nota.setEstudiante(estudiante);
            nota.setMateria(materia);
            nota.setCalificacion(p.getCalificacion());

            notas.add(nota);
        }
        estudiante.setNotas(notas);
        Estudiante guardado = estudianteRepository.save(estudiante);
        return estudianteMapper.toDTO(guardado);
    }

    @Transactional
    @Override
    public EstudianteDTO update(Long aLong, EstudianteDTO estudianteDTO) throws ServiceException {
        try {
            Estudiante estudiante1 = estudianteRepository.findById(aLong).orElseThrow(() -> new ServiceException("No existe el estudiante"));
            estudiante1.setNombre(estudianteDTO.getNombre());
            estudiante1.setApellido(estudianteDTO.getApellido());
            estudiante1.setDireccion(estudianteDTO.getDireccion());
            estudiante1.setTelefono(estudianteDTO.getTelefono());
            return estudianteMapper.toDTO(estudianteRepository.save(estudiante1));
        } catch (ResourceNotFoundException e) {
            throw (e);
        } catch (Exception e) {
            throw new ServiceException("Error al actualizar el estudiante: "+e);
        }
    }

    @Transactional
    @Override
    public EstudianteDTO findById(Long aLong) throws ServiceException {
        if (aLong == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }

        Estudiante estu = estudianteRepository.findById(aLong)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrada con ID: " + aLong));

        return estudianteMapper.toDTO(estu);
    }

    @Transactional
    @Override
    public void deleteById(Long aLong) throws ServiceException {
        if (aLong == null) {
            throw new IllegalArgumentException("El ID no puede ser nulo");
        }

        if (!estudianteRepository.existsById(aLong)) {
            throw new ResourceNotFoundException("Estudiante no encontrada con ID: " + aLong);
        }

        try {
            estudianteRepository.deleteById(aLong);
        } catch (DataIntegrityViolationException ex) {
            throw new RuntimeException("No se puede eliminar el estudiante porque tiene materias asociados", ex);
        }
    }

    @Transactional
    @Override
    public List<EstudianteDTO> findAll() throws ServiceException {
        List<Estudiante> estudiantes = estudianteRepository.findAll();
        return estudiantes.stream()
                .map(estudianteMapper::toDTO)
                .toList();
    }
}
