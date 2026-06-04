package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.VetDTO;
import com.tecsup.petclinic.entities.Vet;
import com.tecsup.petclinic.exceptions.VetNotFoundException;
import com.tecsup.petclinic.repositories.VetRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class VetServiceImpl implements VetService {

    private final VetRepository vetRepository;

    public VetServiceImpl(VetRepository vetRepository) {
        this.vetRepository = vetRepository;
    }

    @Override
    public List<VetDTO> findAll() {
        List<VetDTO> result = new ArrayList<>();
        vetRepository.findAll().forEach(vet -> result.add(toDTO(vet)));
        return result;
    }

    @Override
    public VetDTO findById(Integer id) throws VetNotFoundException {
        Vet vet = vetRepository.findById(id)
                .orElseThrow(() -> new VetNotFoundException("Vet not found: " + id));
        return toDTO(vet);
    }

    @Override
    public VetDTO create(VetDTO dto) {
        Vet vet = toEntity(dto);
        return toDTO(vetRepository.save(vet));
    }

    @Override
    public VetDTO update(VetDTO dto) throws VetNotFoundException {
        Vet vet = vetRepository.findById(dto.getId())
                .orElseThrow(() -> new VetNotFoundException("Vet not found: " + dto.getId()));
        vet.setFirstName(dto.getFirstName());
        vet.setLastName(dto.getLastName());
        return toDTO(vetRepository.save(vet));
    }

    @Override
    public void delete(Integer id) throws VetNotFoundException {
        if (!vetRepository.existsById(id))
            throw new VetNotFoundException("Vet not found: " + id);
        vetRepository.deleteById(id);
    }

    private VetDTO toDTO(Vet vet) {
        return VetDTO.builder()
                .id(vet.getId())
                .firstName(vet.getFirstName())
                .lastName(vet.getLastName())
                .build();
    }

    private Vet toEntity(VetDTO dto) {
        Vet vet = new Vet();
        vet.setFirstName(dto.getFirstName());
        vet.setLastName(dto.getLastName());
        return vet;
    }
}