package com.tecsup.petclinic.webs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.tecsup.petclinic.dtos.OwnerDTO;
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
public class OwnerControllerTest {

    private static final ObjectMapper om = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifica que GET /owners retorna la lista y el primer registro tiene id=1.
     * El data.sql inserta owner id=1: George Franklin.
     */
    @Test
    public void testFindAllOwners() throws Exception {
        final int ID_FIRST_RECORD = 1;

        this.mockMvc.perform(get("/owners"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$[0].id", is(ID_FIRST_RECORD)));
    }

    /**
     * Verifica que GET /owners/1 retorna al owner con los datos correctos del data.sql.
     */
    @Test
    public void testFindOwnerOK() throws Exception {
        String FIRST_NAME = "George";
        String LAST_NAME = "Franklin";
        String ADDRESS = "110 W. Liberty St.";
        String CITY = "Madison";
        String TELEPHONE = "6085551023";

        this.mockMvc.perform(get("/owners/1"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.firstName", is(FIRST_NAME)))
                .andExpect(jsonPath("$.lastName", is(LAST_NAME)))
                .andExpect(jsonPath("$.address", is(ADDRESS)))
                .andExpect(jsonPath("$.city", is(CITY)))
                .andExpect(jsonPath("$.telephone", is(TELEPHONE)));
    }

    /**
     * Verifica que buscar un owner inexistente retorna 404.
     */
    @Test
    public void testFindOwnerKO() throws Exception {
        mockMvc.perform(get("/owners/999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Verifica que POST /owners crea un nuevo owner y retorna 201.
     */
    @Test
    public void testCreateOwner() throws Exception {
        String FIRST_NAME = "Ana";
        String LAST_NAME = "Garcia";
        String ADDRESS = "Av. Lima 123";
        String CITY = "Lima";
        String TELEPHONE = "999111222";

        OwnerDTO newOwnerDTO = OwnerDTO.builder()
                .firstName(FIRST_NAME)
                .lastName(LAST_NAME)
                .address(ADDRESS)
                .city(CITY)
                .telephone(TELEPHONE)
                .build();

        this.mockMvc.perform(post("/owners")
                        .content(om.writeValueAsString(newOwnerDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName", is(FIRST_NAME)))
                .andExpect(jsonPath("$.lastName", is(LAST_NAME)))
                .andExpect(jsonPath("$.city", is(CITY)));
    }

    /**
     * Verifica el flujo: crea un owner y luego lo elimina.
     */
    @Test
    public void testDeleteOwner() throws Exception {
        OwnerDTO newOwnerDTO = OwnerDTO.builder()
                .firstName("ToDelete")
                .lastName("Owner")
                .address("Calle X")
                .city("Lima")
                .telephone("000000000")
                .build();

        ResultActions mvcActions = mockMvc.perform(post("/owners")
                        .content(om.writeValueAsString(newOwnerDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        // id es Long, JsonPath lo lee como Integer en JSON pequeños
        Number id = JsonPath.parse(response).read("$.id");

        mockMvc.perform(delete("/owners/" + id.longValue()))
                .andExpect(status().isOk());
    }

    /**
     * Verifica que eliminar un owner inexistente retorna 404.
     */
    @Test
    public void testDeleteOwnerKO() throws Exception {
        mockMvc.perform(delete("/owners/9999"))
                .andExpect(status().isNotFound());
    }

    /**
     * Verifica el flujo completo: crea, actualiza y verifica los datos actualizados, luego limpia.
     */
    @Test
    public void testUpdateOwner() throws Exception {
        OwnerDTO newOwnerDTO = OwnerDTO.builder()
                .firstName("Original")
                .lastName("Name")
                .address("Av. Original 1")
                .city("Lima")
                .telephone("111111111")
                .build();

        // CREATE
        ResultActions mvcActions = mockMvc.perform(post("/owners")
                        .content(om.writeValueAsString(newOwnerDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isCreated());

        String response = mvcActions.andReturn().getResponse().getContentAsString();
        Number id = JsonPath.parse(response).read("$.id");

        // UPDATE
        OwnerDTO upOwnerDTO = OwnerDTO.builder()
                .firstName("Updated")
                .lastName("Owner")
                .address("Av. Nueva 999")
                .city("Arequipa")
                .telephone("999999999")
                .build();

        mockMvc.perform(put("/owners/" + id.longValue())
                        .content(om.writeValueAsString(upOwnerDTO))
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        // FIND - verificar datos actualizados
        mockMvc.perform(get("/owners/" + id.longValue()))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Updated")))
                .andExpect(jsonPath("$.lastName", is("Owner")))
                .andExpect(jsonPath("$.city", is("Arequipa")));

        // DELETE - limpiar
        mockMvc.perform(delete("/owners/" + id.longValue()))
                .andExpect(status().isOk());
    }
}