package com.tecsup.petclinic.webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.VisitDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest
@Slf4j
public class VisitControllerTest {

    private static final ObjectMapper om = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifica que GET /visits retorna la lista y el primer registro tiene id=1.
     * El data.sql inserta visit id=1 para pet_id=7.
     */
    @Test
    public void testFindAllVisits() throws Exception {
        final int ID_FIRST_RECORD = 1;

        this.mockMvc.perform(get("/visits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$[0].id", is(ID_FIRST_RECORD)));
    }

    /**
     * Verifica que GET /visits/1 retorna la visita con los datos del data.sql.
     * Visit id=1: pet_id=7, visit_date=2010-03-04, description="rabies shot"
     */
    @Test
    public void testFindVisitOK() throws Exception {
        String DESCRIPTION = "rabies shot";
        String VISIT_DATE = "2010-03-04";
        int PET_ID = 7;

        this.mockMvc.perform(get("/visits/1"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.description", is(DESCRIPTION)))
                .andExpect(jsonPath("$.visitDate", is(VISIT_DATE)))
                .andExpect(jsonPath("$.petId", is(PET_ID)));
    }

    /**
     * Verifica que buscar una visita inexistente retorna 404.
     */
    @Test
    public void testFindVisitKO() throws Exception {
        mockMvc.perform(get("/visits/999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Verifica que POST /visits crea una nueva visita y retorna 201.
     * Usa pet_id=1 que existe en data.sql.
     */
    @Test
    public void testCreateVisit() throws Exception {
        long PET_ID = 1L;
        String VISIT_DATE = "2024-06-01";
        String DESCRIPTION = "routine checkup";

        VisitDTO newVisitDTO = VisitDTO.builder()
                .petId(PET_ID)
                .visitDate(VISIT_DATE)
                .description(DESCRIPTION)
                .build();

        this.mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description", is(DESCRIPTION)))
                .andExpect(jsonPath("$.visitDate", is(VISIT_DATE)));
    }

    /**
     * Verifica el flujo: crea una visita y luego la elimina.
     */
    @Test
    public void testDeleteVisit() throws Exception {
        VisitDTO newVisitDTO = VisitDTO.builder()
                .petId(1L)
                .visitDate("2024-07-10")
                .description("toDelete visit")
                .build();

        ResultActions mvcActions = mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Number id = JsonPath.parse(response).read("$.id");

        mockMvc.perform(delete("/visits/" + id.longValue()))
                .andExpect(status().isOk());
    }

    /**
     * Verifica que intentar eliminar una visita inexistente retorna 404.
     */
    @Test
    public void testDeleteVisitKO() throws Exception {
        mockMvc.perform(delete("/visits/9999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Verifica el flujo completo: crea, actualiza descripción y verifica, luego limpia.
     */
    @Test
    public void testUpdateVisit() throws Exception {
        String DESCRIPTION = "initial visit";
        String UP_DESCRIPTION = "follow-up visit";
        String VISIT_DATE = "2024-08-01";
        String UP_VISIT_DATE = "2024-08-15";

        VisitDTO newVisitDTO = VisitDTO.builder()
                .petId(1L)
                .visitDate(VISIT_DATE)
                .description(DESCRIPTION)
                .build();

        // CREATE
        ResultActions mvcActions = mockMvc.perform(post("/visits")
                        .content(om.writeValueAsString(newVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Number id = JsonPath.parse(response).read("$.id");

        // UPDATE
        VisitDTO upVisitDTO = VisitDTO.builder()
                .id(id.longValue())
                .visitDate(UP_VISIT_DATE)
                .description(UP_DESCRIPTION)
                .build();

        mockMvc.perform(put("/visits/" + id.longValue())
                        .content(om.writeValueAsString(upVisitDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        // FIND - verificar datos actualizados
        mockMvc.perform(get("/visits/" + id.longValue()))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is(UP_DESCRIPTION)))
                .andExpect(jsonPath("$.visitDate", is(UP_VISIT_DATE)));

        // DELETE - limpiar
        mockMvc.perform(delete("/visits/" + id.longValue()))
                .andExpect(status().isOk());
    }
}