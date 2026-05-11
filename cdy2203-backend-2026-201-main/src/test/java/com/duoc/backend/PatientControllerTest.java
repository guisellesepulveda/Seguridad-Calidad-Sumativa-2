package com.duoc.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = PatientController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientRepository patientRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testCreatePatient_Success() throws Exception {
        Patient patient = new Patient();
        patient.setName("Buddy");
        patient.setSpecies("Dog");

        Mockito.when(patientRepository.save(any(Patient.class))).thenReturn(patient);

        mockMvc.perform(post("/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isCreated());
    }

    @Test
    void testGetAllPatients() throws Exception {
        Patient patient = new Patient();
        patient.setName("Buddy");

        Mockito.when(patientRepository.findAll()).thenReturn(Arrays.asList(patient));

        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetPatientById_Found() throws Exception {
        Patient patient = new Patient();
        patient.setId(1);
        patient.setName("Buddy");

        Mockito.when(patientRepository.findById(1)).thenReturn(Optional.of(patient));

        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Buddy"));
    }

    @Test
    void testGetPatientById_NotFound() throws Exception {
        Mockito.when(patientRepository.findById(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/patients/99"))
                .andExpect(status().isNotFound());
    }
}
