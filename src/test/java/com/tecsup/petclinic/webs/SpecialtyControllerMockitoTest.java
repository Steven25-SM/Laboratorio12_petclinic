package com.tecsup.petclinic.webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.SpecialtyDTO;
import com.tecsup.petclinic.exceptions.SpecialtyNotFoundException;
import com.tecsup.petclinic.services.SpecialtyService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de Integración con Mockito - SpecialtyController
 * Ejercicio 3 - Laboratorio N° 12
 *
 * El SpecialtyService es mockeado con @MockitoBean.
 * Solo se prueba la lógica del controlador y el contrato JSON,
 * sin acceder a la base de datos.
 */
@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class SpecialtyControllerMockitoTest {

    private static final ObjectMapper om = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpecialtyService specialtyService;

    @BeforeEach
    void setUp() { }

    @AfterEach
    void tearDown() { }

    // -------------------------------------------------------
    // testFindAllSpecialties — GET /specialties → 200 OK, lista
    // -------------------------------------------------------
    @Test
    public void testFindAllSpecialties() throws Exception {

        int NRO_RECORD     = 3;
        int ID_FIRST_RECORD = 1;

        List<SpecialtyDTO> specialtyTOs = List.of(
                SpecialtyDTO.builder().id(1).name("radiology").build(),
                SpecialtyDTO.builder().id(2).name("surgery").build(),
                SpecialtyDTO.builder().id(3).name("dentistry").build()
        );

        Mockito.when(specialtyService.findAll())
                .thenReturn(specialtyTOs);

        this.mockMvc.perform(get("/specialties"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.size()", is(NRO_RECORD)))
                .andExpect(jsonPath("$[0].id", is(ID_FIRST_RECORD)));
    }

    // -------------------------------------------------------
    // testFindSpecialtyOK — GET /specialties/1 → 200 OK
    // -------------------------------------------------------
    @Test
    public void testFindSpecialtyOK() throws Exception {

        SpecialtyDTO specialtyTO = SpecialtyDTO.builder()
                .id(1)
                .name("radiology")
                .build();

        Mockito.when(specialtyService.findById(specialtyTO.getId()))
                .thenReturn(specialtyTO);

        this.mockMvc.perform(get("/specialties/1"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id",   is(specialtyTO.getId())))
                .andExpect(jsonPath("$.name", is(specialtyTO.getName())));
    }

    // -------------------------------------------------------
    // testFindSpecialtyKO — GET /specialties/999 → 404
    // -------------------------------------------------------
    @Test
    public void testFindSpecialtyKO() throws Exception {

        Integer ID_NOT_EXIST = 999;

        Mockito.when(specialtyService.findById(ID_NOT_EXIST))
                .thenThrow(new SpecialtyNotFoundException("Specialty not found: " + ID_NOT_EXIST));

        mockMvc.perform(get("/specialties/" + ID_NOT_EXIST))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------
    // testCreateSpecialty — POST /specialties → 201 Created
    // -------------------------------------------------------
    @Test
    public void testCreateSpecialty() throws Exception {

        SpecialtyDTO newSpecialtyTO = SpecialtyDTO.builder()
                .id(-1)
                .name("neurology")
                .build();

        Mockito.when(specialtyService.create(newSpecialtyTO))
                .thenReturn(newSpecialtyTO);

        this.mockMvc.perform(post("/specialties")
                        .content(om.writeValueAsString(newSpecialtyTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is(newSpecialtyTO.getName())));
    }

    // -------------------------------------------------------
    // testDeleteSpecialty — POST + DELETE → 200 OK
    // -------------------------------------------------------
    @Test
    public void testDeleteSpecialty() throws Exception {

        // ------------ Create (mockeado) ---------------
        SpecialtyDTO newSpecialtyTO = SpecialtyDTO.builder()
                .id(100)
                .name("toDeleteSpecialty")
                .build();

        Mockito.when(specialtyService.create(newSpecialtyTO))
                .thenReturn(newSpecialtyTO);

        ResultActions mvcActions = mockMvc.perform(post("/specialties")
                        .content(om.writeValueAsString(newSpecialtyTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        // ------------ Delete (mockeado) ---------------
        Mockito.doNothing().when(specialtyService).delete(id);

        mockMvc.perform(delete("/specialties/" + id))
                .andExpect(status().isOk());
    }

    // -------------------------------------------------------
    // testDeleteSpecialtyKO — DELETE /specialties/9999 → 404
    // -------------------------------------------------------
    @Test
    public void testDeleteSpecialtyKO() throws Exception {

        Integer ID_NOT_EXIST = 9999;

        Mockito.doThrow(new SpecialtyNotFoundException("Specialty not found: " + ID_NOT_EXIST))
                .when(specialtyService).delete(ID_NOT_EXIST);

        mockMvc.perform(delete("/specialties/" + ID_NOT_EXIST))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------
    // testUpdateSpecialty — POST + PUT + GET → 200 OK
    // -------------------------------------------------------
    @Test
    public void testUpdateSpecialty() throws Exception {

        String NAME    = "cardiology";
        String UP_NAME = "oncology";

        // Specialty inicial
        SpecialtyDTO newSpecialtyTO = SpecialtyDTO.builder()
                .id(200)
                .name(NAME)
                .build();

        // Specialty actualizada
        SpecialtyDTO upSpecialtyTO = SpecialtyDTO.builder()
                .id(200)
                .name(UP_NAME)
                .build();

        // Mock create
        Mockito.when(specialtyService.create(newSpecialtyTO))
                .thenReturn(newSpecialtyTO);

        // Mock update
        Mockito.when(specialtyService.update(upSpecialtyTO))
                .thenReturn(upSpecialtyTO);

        // Mock findById tras update
        Mockito.when(specialtyService.findById(200))
                .thenReturn(upSpecialtyTO);

        // CREATE
        ResultActions mvcActions = mockMvc.perform(post("/specialties")
                        .content(om.writeValueAsString(newSpecialtyTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        // UPDATE
        mockMvc.perform(put("/specialties/" + id)
                        .content(om.writeValueAsString(upSpecialtyTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        // FIND - verificar actualización
        mockMvc.perform(get("/specialties/" + id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id",   is(id)))
                .andExpect(jsonPath("$.name", is(UP_NAME)));

        // DELETE - limpiar (mockeado)
        Mockito.doNothing().when(specialtyService).delete(id);
        mockMvc.perform(delete("/specialties/" + id))
                .andExpect(status().isOk());
    }
}