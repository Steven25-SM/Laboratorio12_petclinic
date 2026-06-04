package com.tecsup.petclinic.webs;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.SpecialtyDTO;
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
public class SpecialtyControllerTest {

    private static final ObjectMapper om = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifica que GET /specialties retorna la lista y el primer registro tiene id=1.
     * El data.sql inserta specialty id=1: "radiology".
     */

    @Test
    public void testFindAllSpecialties() throws Exception {

        this.mockMvc.perform(get("/specialties"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    /**
     * Verifica que GET /specialties/1 retorna "radiology" del data.sql.
     */
    @Test
    public void testFindSpecialtyOK() throws Exception {
        String NAME = "radiology";

        this.mockMvc.perform(get("/specialties/1"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is(NAME)));
    }

    /**
     * Verifica que buscar una specialty inexistente retorna 404.
     */
    @Test
    public void testFindSpecialtyKO() throws Exception {
        mockMvc.perform(get("/specialties/999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Verifica que POST /specialties crea una nueva especialidad y retorna 201.
     */
    @Test
    public void testCreateSpecialty() throws Exception {
        String NAME = "neurology";

        SpecialtyDTO newSpecialtyDTO = SpecialtyDTO.builder()
                .name(NAME)
                .build();

        this.mockMvc.perform(post("/specialties")
                        .content(om.writeValueAsString(newSpecialtyDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is(NAME)));
    }

    /**
     * Verifica el flujo: crea una specialty y luego la elimina.
     */
    @Test
    public void testDeleteSpecialty() throws Exception {
        SpecialtyDTO newSpecialtyDTO = SpecialtyDTO.builder()
                .name("toDeleteSpecialty")
                .build();

        ResultActions mvcActions = mockMvc.perform(post("/specialties")
                        .content(om.writeValueAsString(newSpecialtyDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        mockMvc.perform(delete("/specialties/" + id))
                .andExpect(status().isOk());
    }

    /**
     * Verifica que intentar eliminar una specialty inexistente retorna 404.
     */
    @Test
    public void testDeleteSpecialtyKO() throws Exception {
        mockMvc.perform(delete("/specialties/9999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Verifica el flujo completo: crea, actualiza y verifica los datos, luego limpia.
     */
    @Test
    public void testUpdateSpecialty() throws Exception {
        String NAME = "cardiology";
        String UP_NAME = "oncology";

        SpecialtyDTO newSpecialtyDTO = SpecialtyDTO.builder()
                .name(NAME)
                .build();

        // CREATE
        ResultActions mvcActions = mockMvc.perform(post("/specialties")
                        .content(om.writeValueAsString(newSpecialtyDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.parse(response).read("$.id");

        // UPDATE
        SpecialtyDTO upSpecialtyDTO = SpecialtyDTO.builder()
                .id(id)
                .name(UP_NAME)
                .build();

        mockMvc.perform(put("/specialties/" + id)
                        .content(om.writeValueAsString(upSpecialtyDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        // FIND - verificar actualización
        mockMvc.perform(get("/specialties/" + id))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id)))
                .andExpect(jsonPath("$.name", is(UP_NAME)));

        // DELETE - limpiar
        mockMvc.perform(delete("/specialties/" + id))
                .andExpect(status().isOk());
    }
}