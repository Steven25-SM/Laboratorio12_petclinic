package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.SpecialtyDTO;
import com.tecsup.petclinic.entities.Specialty;
import com.tecsup.petclinic.exceptions.SpecialtyNotFoundException;
import com.tecsup.petclinic.repositories.SpecialtyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class SpecialtyServiceImpl implements SpecialtyService {

    private final SpecialtyRepository specialtyRepository;

    public SpecialtyServiceImpl(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    @Override
    public List<SpecialtyDTO> findAll() {
        List<SpecialtyDTO> result = new ArrayList<>();
        specialtyRepository.findAll().forEach(s -> result.add(toDTO(s)));
        return result;
    }

    @Override
    public SpecialtyDTO findById(Integer id) throws SpecialtyNotFoundException {
        Specialty s = specialtyRepository.findById(id)
                .orElseThrow(() -> new SpecialtyNotFoundException("Specialty not found: " + id));
        return toDTO(s);
    }

    @Override
    public SpecialtyDTO create(SpecialtyDTO dto) {
        return toDTO(specialtyRepository.save(toEntity(dto)));
    }

    @Override
    public SpecialtyDTO update(SpecialtyDTO dto) throws SpecialtyNotFoundException {
        Specialty s = specialtyRepository.findById(dto.getId())
                .orElseThrow(() -> new SpecialtyNotFoundException("Specialty not found: " + dto.getId()));
        s.setName(dto.getName());
        return toDTO(specialtyRepository.save(s));
    }

    @Override
    public void delete(Integer id) throws SpecialtyNotFoundException {
        if (!specialtyRepository.existsById(id))
            throw new SpecialtyNotFoundException("Specialty not found: " + id);
        specialtyRepository.deleteById(id);
    }

    private SpecialtyDTO toDTO(Specialty s) {
        return SpecialtyDTO.builder()
                .id(s.getId())
                .name(s.getName())
                .build();
    }

    private Specialty toEntity(SpecialtyDTO dto) {
        Specialty s = new Specialty();
        s.setName(dto.getName());
        return s;
    }
}