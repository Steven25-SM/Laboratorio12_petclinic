package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.VisitDTO;
import com.tecsup.petclinic.entities.Pet;
import com.tecsup.petclinic.entities.Visit;
import com.tecsup.petclinic.exceptions.VisitNotFoundException;
import com.tecsup.petclinic.repositories.PetRepository;
import com.tecsup.petclinic.repositories.VisitRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class VisitServiceImpl implements VisitService {

    private final VisitRepository visitRepository;
    private final PetRepository petRepository;

    public VisitServiceImpl(VisitRepository visitRepository, PetRepository petRepository) {
        this.visitRepository = visitRepository;
        this.petRepository = petRepository;
    }

    @Override
    public List<VisitDTO> findAll() {
        List<VisitDTO> result = new ArrayList<>();
        visitRepository.findAll().forEach(v -> result.add(toDTO(v)));
        return result;
    }

    @Override
    public VisitDTO findById(Long id) throws VisitNotFoundException {
        Visit v = visitRepository.findById(id)
                .orElseThrow(() -> new VisitNotFoundException("Visit not found: " + id));
        return toDTO(v);
    }

    @Override
    public VisitDTO create(VisitDTO dto) {
        Visit v = toEntity(dto);
        return toDTO(visitRepository.save(v));
    }

    @Override
    public VisitDTO update(VisitDTO dto) throws VisitNotFoundException {
        Visit v = visitRepository.findById(dto.getId())
                .orElseThrow(() -> new VisitNotFoundException("Visit not found: " + dto.getId()));
        v.setDescription(dto.getDescription());
        if (dto.getVisitDate() != null)
            v.setVisitDate(LocalDate.parse(dto.getVisitDate()));
        return toDTO(visitRepository.save(v));
    }

    @Override
    public void delete(Long id) throws VisitNotFoundException {
        if (!visitRepository.existsById(id))
            throw new VisitNotFoundException("Visit not found: " + id);
        visitRepository.deleteById(id);
    }

    private VisitDTO toDTO(Visit v) {
        return VisitDTO.builder()
                .id(v.getId())
                .petId(v.getPet() != null ? v.getPet().getId().longValue() : null)
                .visitDate(v.getVisitDate() != null ? v.getVisitDate().toString() : null)
                .description(v.getDescription())
                .build();
    }

    private Visit toEntity(VisitDTO dto) {
        Visit v = new Visit();
        v.setDescription(dto.getDescription());
        if (dto.getVisitDate() != null)
            v.setVisitDate(LocalDate.parse(dto.getVisitDate()));
        if (dto.getPetId() != null) {
            Pet pet = petRepository.findById(Math.toIntExact(dto.getPetId()))
                    .orElse(null);
            v.setPet(pet);
        }
        return v;
    }
}