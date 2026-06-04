package com.tecsup.petclinic.services;

import com.tecsup.petclinic.dtos.OwnerDTO;
import com.tecsup.petclinic.entities.Owner;
import com.tecsup.petclinic.exceptions.OwnerNotFoundException;
import com.tecsup.petclinic.repositories.OwnerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;

    public OwnerServiceImpl(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    @Override
    public List<OwnerDTO> findAll() {
        List<OwnerDTO> result = new ArrayList<>();
        ownerRepository.findAll().forEach(o -> result.add(toDTO(o)));
        return result;
    }

    @Override
    public OwnerDTO findById(Long id) throws OwnerNotFoundException {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new OwnerNotFoundException("Owner not found: " + id));
        return toDTO(owner);
    }

    @Override
    public OwnerDTO create(OwnerDTO dto) {
        return toDTO(ownerRepository.save(toEntity(dto)));
    }

    @Override
    public OwnerDTO update(OwnerDTO dto) throws OwnerNotFoundException {
        Owner owner = ownerRepository.findById(dto.getId())
                .orElseThrow(() -> new OwnerNotFoundException("Owner not found: " + dto.getId()));
        owner.setFirstName(dto.getFirstName());
        owner.setLastName(dto.getLastName());
        owner.setAddress(dto.getAddress());
        owner.setCity(dto.getCity());
        owner.setTelephone(dto.getTelephone());
        return toDTO(ownerRepository.save(owner));
    }

    @Override
    public void delete(Long id) throws OwnerNotFoundException {
        if (!ownerRepository.existsById(id))
            throw new OwnerNotFoundException("Owner not found: " + id);
        ownerRepository.deleteById(id);
    }

    private OwnerDTO toDTO(Owner o) {
        return OwnerDTO.builder()
                .id(o.getId())
                .firstName(o.getFirstName())
                .lastName(o.getLastName())
                .address(o.getAddress())
                .city(o.getCity())
                .telephone(o.getTelephone())
                .build();
    }

    private Owner toEntity(OwnerDTO dto) {
        Owner o = new Owner();
        o.setFirstName(dto.getFirstName());
        o.setLastName(dto.getLastName());
        o.setAddress(dto.getAddress());
        o.setCity(dto.getCity());
        o.setTelephone(dto.getTelephone());
        return o;
    }
}