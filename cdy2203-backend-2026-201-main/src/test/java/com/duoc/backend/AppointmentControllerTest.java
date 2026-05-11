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

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AppointmentController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentRepository appointmentRepository;

    @MockitoBean
    private PatientRepository patientRepository;

    @MockitoBean
    private UserService userService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testGetAllAppointments() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setId(1);

        Mockito.when(appointmentRepository.findAll()).thenReturn(Collections.singletonList(appointment));

        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void testGetAppointmentById_Found() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setId(1);

        Mockito.when(appointmentRepository.findById(1)).thenReturn(Optional.of(appointment));

        mockMvc.perform(get("/appointments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetAppointmentById_NotFound() throws Exception {
        Mockito.when(appointmentRepository.findById(anyInt())).thenReturn(Optional.empty());

        mockMvc.perform(get("/appointments/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateAppointment_Success() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatientId(1);

        Mockito.when(patientRepository.existsById(1)).thenReturn(true);
        Mockito.when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        mockMvc.perform(post("/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointment)))
                .andExpect(status().isCreated());
    }

    @Test
    void testCreateAppointment_PatientNotFound() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatientId(1);

        Mockito.when(patientRepository.existsById(1)).thenReturn(false);

        mockMvc.perform(post("/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointment)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDeleteAppointment_Success() throws Exception {
        Mockito.when(appointmentRepository.existsById(1)).thenReturn(true);
        Mockito.doNothing().when(appointmentRepository).deleteById(1);

        mockMvc.perform(delete("/appointments/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteAppointment_NotFound() throws Exception {
        Mockito.when(appointmentRepository.existsById(99)).thenReturn(false);

        mockMvc.perform(delete("/appointments/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAppointmentsForPatient_Found() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatientId(1);

        Mockito.when(patientRepository.existsById(1)).thenReturn(true);
        Mockito.when(appointmentRepository.findByPatientId(1)).thenReturn(Collections.singletonList(appointment));

        mockMvc.perform(get("/appointments/patient/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAppointmentsForPatient_NotFound() throws Exception {
        Mockito.when(patientRepository.existsById(99)).thenReturn(false);

        mockMvc.perform(get("/appointments/patient/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateAppointment_Success() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatientId(1);

        Mockito.when(appointmentRepository.existsById(1)).thenReturn(true);
        Mockito.when(patientRepository.existsById(1)).thenReturn(true);
        Mockito.when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        mockMvc.perform(put("/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointment)))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateAppointment_NotFound() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatientId(1);

        Mockito.when(appointmentRepository.existsById(99)).thenReturn(false);

        mockMvc.perform(put("/appointments/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointment)))
                .andExpect(status().isNotFound());
    }
}