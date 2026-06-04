package com.tecsup.petclinic.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VisitDTO {
    private Long id;
    private Long petId;
    private String visitDate;
    private String description;
}