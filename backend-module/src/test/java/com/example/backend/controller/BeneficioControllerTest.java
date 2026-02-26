package com.example.backend.controller;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.service.BeneficioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BeneficioController.class)
class BeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private BeneficioService service;

    private BeneficioDTO beneficioDTO;

    @BeforeEach
    void setUp() {
        beneficioDTO = BeneficioDTO.builder()
                .id(1L)
                .nome("Vale Alimentação")
                .descricao("Benefício de alimentação")
                .valor(new BigDecimal("500.00"))
                .ativo(true)
                .build();
    }

    @Test
    void deveListarTodosBeneficios() throws Exception {
        List<BeneficioDTO> beneficios = Arrays.asList(beneficioDTO);
        when(service.listarTodos()).thenReturn(beneficios);
        mockMvc.perform(get("/api/v1/beneficios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Vale Alimentação"))
                .andExpect(jsonPath("$[0].valor").value(500.00));
        verify(service).listarTodos();
    }

    @Test
    void deveBuscarBeneficioPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(beneficioDTO);
        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Vale Alimentação"));
        verify(service).buscarPorId(1L);
    }

    @Test
    void deveCriarBeneficio() throws Exception {
        when(service.criar(any(BeneficioDTO.class))).thenReturn(beneficioDTO);
        mockMvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(beneficioDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Vale Alimentação"));
        verify(service).criar(any(BeneficioDTO.class));
    }

    @Test
    void deveRealizarTransferencia() throws Exception {
        TransferenciaDTO transferenciaDTO = TransferenciaDTO.builder()
                .fromId(1L)
                .toId(2L)
                .amount(new BigDecimal("100.00"))
                .build();
        doNothing().when(service).transferir(any(TransferenciaDTO.class));
        mockMvc.perform(post("/api/v1/beneficios/transferir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferenciaDTO)))
                .andExpect(status().isOk());
        verify(service).transferir(any(TransferenciaDTO.class));
    }

    @Test
    void deveRetornarErroQuandoValidacaoFalha() throws Exception {
        BeneficioDTO dtoInvalido = BeneficioDTO.builder()
                .nome("")  
                .valor(new BigDecimal("-10.00"))  
                .build();
        mockMvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoInvalido)))
                .andExpect(status().isBadRequest());
    }
    
}
