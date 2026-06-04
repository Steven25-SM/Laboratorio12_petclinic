package com.tecsup.petclinic.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VetDTO {
    private Integer id;
    private String firstName;
    private String lastName;
}