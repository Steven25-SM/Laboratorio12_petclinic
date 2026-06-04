package com.tecsup.petclinic.webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.VisitDTO;
import com.tecsup.petclinic.exceptions.VisitNotFoundException;
import com.tecsup.petclinic.services.VisitService;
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
 * Pruebas de Integración con Mockito - VisitController
 * Ejercicio 4 - Laboratorio N° 12
 *
 * El VisitService es mockeado con @MockitoBean.
 * Solo se prueba la lógica del controlador y el contrato JSON,
 * sin acceder a la base de datos.
 *
 * Datos del VisitDTO:
 *   id (Long), petId (Long), visitDate (String), description (String)
 *
 * Datos semilla (data.sql):
 *   id=1  pet_id=7  visit_date='2010-03-04'  description='rabies shot'
 */
@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class VisitControllerMockitoTest {

    private static final ObjectMapper om = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VisitService visitService;

    @BeforeEach
    void setUp() { }

    @AfterEach
    void tearDown() { }

    // -------------------------------------------------------
    // testFindAllVisits — GET /visits → 200 OK, lista
    // -------------------------------------------------------
    @Test
    public void testFindAllVisits() throws Exception {

        int NRO_RECORD      = 3;
        int ID_FIRST_RECORD = 1;

        List<VisitDTO> visitTOs = List.of(
                VisitDTO.builder().id(1L).petId(7L).visitDate("2010-03-04").description("rabies shot").build(),
                VisitDTO.builder().id(2L).petId(8L).visitDate("2011-03-04").description("rabies shot").build(),
                VisitDTO.builder().id(3L).petId(8L).visitDate("2009-06-04").description("neutered").build()
        );

        Mockito.when(visitService.findAll())
                .thenReturn(visitTOs);

        this.mockMvc.perform(get("/visits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.size()", is(NRO_RECORD)))
                .andExpect(jsonPath("$[0].id", is(ID_FIRST_RECORD)));
    }

    // -------------------------------------------------------
    // testFindVisitOK — GET /visits/1 → 200 OK
    // -------------------------------------------------------
    @Test
    public void testFindVisitOK() throws Exception {

        VisitDTO visitTO = VisitDTO.builder()
                .id(1L)
                .petId(7L)
                .visitDate("2010-03-04")
                .description("rabies shot")
                .build();

        Mockito.when(visitService.findById(visitTO.getId()))
                .thenReturn(visitTO);

        this.mockMvc.perform(get("/visits/1"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id",          is(visitTO.getId().intValue())))
                .andExpect(jsonPath("$.description", is(visitTO.getDescription())))
                .andExpect(jsonPath("$.visitDate",   is(visitTO.getVisitDate())))
                .andExpect(jsonPath("$.petId",       is(visitTO.getPetId().intValue())));
    }

    // -------------------------------------------------------
    // testFindVisitKO — GET /visits/999 → 404
    // -------------------------------------------------------
    @Test
    public void testFindVisitKO() throws Exception {

        Long ID_NOT_EXIST = 999L;

        Mockito.when(visitService.findById(ID_NOT_EXIST))
                .thenThrow(new VisitNotFoundException("Visit not found: " + ID_NOT_EXIST));

        mockMvc.perform(get("/visits/" + ID_NOT_EXIST))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------
    // testCreateVisit — POST /visits → 201 Created
    // -------------------------------------------------------
    @Test
    public void testCreateVisit() throws Exception {

        VisitDTO newVisitTO = VisitDTO.builder()
                .id(-1L)
                .petId(1L)
                .visitDate("2024-06-01")
                .description("routine checkup")
                .build();

        Mockito.when(visitService.create(newVisitTO))
                .thenReturn(newVisitTO);

        this.mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description", is(newVisitTO.getDescription())))
                .andExpect(jsonPath("$.visitDate",   is(newVisitTO.getVisitDate())));
    }

    // -------------------------------------------------------
    // testDeleteVisit — POST + DELETE → 200 OK
    // -------------------------------------------------------
    @Test
    public void testDeleteVisit() throws Exception {

        // ------------ Create (mockeado) ---------------
        VisitDTO newVisitTO = VisitDTO.builder()
                .id(10000L)
                .petId(1L)
                .visitDate("2024-07-10")
                .description("toDelete visit")
                .build();

        Mockito.when(visitService.create(newVisitTO))
                .thenReturn(newVisitTO);

        ResultActions mvcActions = mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Number id = JsonPath.parse(response).read("$.id");

        // ------------ Delete (mockeado) ---------------
        Mockito.doNothing().when(visitService).delete(id.longValue());

        mockMvc.perform(delete("/visits/" + id.longValue()))
                .andExpect(status().isOk());
    }

    // -------------------------------------------------------
    // testDeleteVisitKO — DELETE /visits/9999 → 404
    // -------------------------------------------------------
    @Test
    public void testDeleteVisitKO() throws Exception {

        Long ID_NOT_EXIST = 9999L;

        Mockito.doThrow(new VisitNotFoundException("Visit not found: " + ID_NOT_EXIST))
                .when(visitService).delete(ID_NOT_EXIST);

        mockMvc.perform(delete("/visits/" + ID_NOT_EXIST))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------
    // testUpdateVisit — POST + PUT + GET → 200 OK
    // -------------------------------------------------------
    @Test
    public void testUpdateVisit() throws Exception {

        String DESCRIPTION    = "initial visit";
        String UP_DESCRIPTION = "follow-up visit";
        String VISIT_DATE     = "2024-08-01";
        String UP_VISIT_DATE  = "2024-08-15";

        // Visita inicial
        VisitDTO newVisitTO = VisitDTO.builder()
                .id(300L)
                .petId(1L)
                .visitDate(VISIT_DATE)
                .description(DESCRIPTION)
                .build();

        // Visita actualizada
        VisitDTO upVisitTO = VisitDTO.builder()
                .id(300L)
                .petId(1L)
                .visitDate(UP_VISIT_DATE)
                .description(UP_DESCRIPTION)
                .build();

        // Mock create
        Mockito.when(visitService.create(newVisitTO))
                .thenReturn(newVisitTO);

        // Mock update
        Mockito.when(visitService.update(upVisitTO))
                .thenReturn(upVisitTO);

        // Mock findById tras update
        Mockito.when(visitService.findById(300L))
                .thenReturn(upVisitTO);

        // CREATE
        ResultActions mvcActions = mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Number id = JsonPath.parse(response).read("$.id");

        // UPDATE
        mockMvc.perform(put("/visits/" + id.longValue())
                        .content(om.writeValueAsString(upVisitTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        // FIND - verificar datos actualizados
        mockMvc.perform(get("/visits/" + id.longValue()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is(UP_DESCRIPTION)))
                .andExpect(jsonPath("$.visitDate",   is(UP_VISIT_DATE)));

        // DELETE - limpiar (mockeado)
        Mockito.doNothing().when(visitService).delete(id.longValue());
        mockMvc.perform(delete("/visits/" + id.longValue()))
                .andExpect(status().isOk());
    }
}