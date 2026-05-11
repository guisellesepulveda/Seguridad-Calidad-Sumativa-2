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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = InvoiceController.class)
@AutoConfigureMockMvc(addFilters = false)
public class InvoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvoiceRepository invoiceRepository;

    @MockitoBean
    private AppointmentRepository appointmentRepository;

    @MockitoBean
    private UserService userService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testGetAllInvoices() throws Exception {
        Invoice invoice = new Invoice();
        invoice.setId(1);

        Mockito.when(invoiceRepository.findAll()).thenReturn(Collections.singletonList(invoice));

        mockMvc.perform(get("/invoices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void testGetInvoiceById_Found() throws Exception {
        Invoice invoice = new Invoice();
        invoice.setId(1);

        Mockito.when(invoiceRepository.findById(1)).thenReturn(Optional.of(invoice));

        mockMvc.perform(get("/invoices/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetInvoiceById_NotFound() throws Exception {
        Mockito.when(invoiceRepository.findById(anyInt())).thenReturn(Optional.empty());

        mockMvc.perform(get("/invoices/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateInvoice_AppointmentNotFound() throws Exception {
        Mockito.when(appointmentRepository.existsById(anyInt())).thenReturn(false);

        Invoice invoice = new Invoice();

        mockMvc.perform(post("/invoices/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invoice)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateInvoice_Conflict() throws Exception {
        Mockito.when(appointmentRepository.existsById(1)).thenReturn(true);
        Mockito.when(invoiceRepository.findByAppointmentId(1)).thenReturn(Collections.singletonList(new Invoice()));

        Invoice invoice = new Invoice();

        mockMvc.perform(post("/invoices/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invoice)))
                .andExpect(status().isConflict());
    }

    @Test
    void testCreateInvoice_Success() throws Exception {
        Mockito.when(appointmentRepository.existsById(1)).thenReturn(true);
        Mockito.when(invoiceRepository.findByAppointmentId(1)).thenReturn(Collections.emptyList());

        Invoice invoice = new Invoice();
        InvoiceLineItem item = new InvoiceLineItem();
        item.setType(InvoiceLineItemType.SERVICE);
        item.setDescription("General Checkup");
        item.setQuantity(1);
        item.setUnitPrice(new BigDecimal("100.00"));

        List<InvoiceLineItem> items = new ArrayList<>();
        items.add(item);
        invoice.setItems(items);

        Mockito.when(invoiceRepository.save(any(Invoice.class))).thenReturn(invoice);

        mockMvc.perform(post("/invoices/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invoice)))
                .andExpect(status().isCreated());
    }

    @Test
    void testCreateInvoice_EmptyItems() throws Exception {
        Mockito.when(appointmentRepository.existsById(1)).thenReturn(true);
        Mockito.when(invoiceRepository.findByAppointmentId(1)).thenReturn(Collections.emptyList());

        Invoice invoice = new Invoice();

        mockMvc.perform(post("/invoices/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invoice)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetInvoiceByAppointment_Found() throws Exception {
        Mockito.when(appointmentRepository.existsById(1)).thenReturn(true);
        Invoice invoice = new Invoice();
        invoice.setId(1);
        Mockito.when(invoiceRepository.findByAppointmentId(1)).thenReturn(Collections.singletonList(invoice));

        mockMvc.perform(get("/invoices/appointment/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetInvoiceByAppointment_AppointmentNotFound() throws Exception {
        Mockito.when(appointmentRepository.existsById(99)).thenReturn(false);

        mockMvc.perform(get("/invoices/appointment/99"))
                .andExpect(status().isNotFound());
    }
}