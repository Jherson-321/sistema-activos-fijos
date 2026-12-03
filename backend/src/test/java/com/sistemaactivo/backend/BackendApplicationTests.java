package com.sistemaactivo.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class BackendApplicationTests {

    @Autowired MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

    @Test
    void swaggerDocumentsDbfOfficeFields() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.ENTIDAD").exists())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.UNIDAD").exists())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.CODOFIC").exists())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.NOMOFIC").exists())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.OBSERV").exists())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.FEULT").exists())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.USUAR").exists())
                .andExpect(jsonPath("$.components.schemas.OficinaDbf.properties.API_ESTADO").exists());
    }

}
