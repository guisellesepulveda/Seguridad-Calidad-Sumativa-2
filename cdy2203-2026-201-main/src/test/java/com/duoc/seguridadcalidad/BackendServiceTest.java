package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BackendServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private BackendService backendService;

    private final String backendBaseUrl = "http://localhost:8080/api";
    private final String jwtToken = "mockJwtToken";

    @BeforeEach
    void setUp() {
        backendService = new BackendService(restTemplate, backendBaseUrl);
    }

    @Test
    void login_Success() {
        AuthRequest request = new AuthRequest();
        request.setUsername("admin");
        request.setPassword("password");

        ResponseEntity<String> responseEntity = new ResponseEntity<>("Bearer mockToken123", HttpStatus.OK);
        when(restTemplate.postForEntity(eq(backendBaseUrl + "/login"), eq(request), eq(String.class)))
                .thenReturn(responseEntity);

        AuthResponse response = backendService.login(request);

        assertNotNull(response);
        assertEquals("mockToken123", response.getToken());
    }

    @Test
    void login_NoBearer() {
        AuthRequest request = new AuthRequest();
        request.setUsername("admin");
        request.setPassword("password");

        ResponseEntity<String> responseEntity = new ResponseEntity<>("mockToken123", HttpStatus.OK);
        when(restTemplate.postForEntity(eq(backendBaseUrl + "/login"), eq(request), eq(String.class)))
                .thenReturn(responseEntity);

        AuthResponse response = backendService.login(request);

        assertNotNull(response);
        assertEquals("mockToken123", response.getToken());
    }

    @Test
    void login_Error() {
        AuthRequest request = new AuthRequest();
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(ex.getStatusCode()).thenReturn(HttpStatus.UNAUTHORIZED);
        when(ex.getResponseBodyAsString()).thenReturn("Unauthorized");

        when(restTemplate.postForEntity(anyString(), any(), eq(String.class))).thenThrow(ex);

        assertThrows(HttpStatusCodeException.class, () -> backendService.login(request));
    }

    @Test
    void getPatients_Success() {
        Map<String, Object>[] mockResponse = new Map[]{Collections.singletonMap("name", "John")};
        ResponseEntity<Map[]> responseEntity = new ResponseEntity<>(mockResponse, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/patients"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getPatients(jwtToken);
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).get("name"));
    }

    @Test
    void getPatients_NullBody() {
        ResponseEntity<Map[]> responseEntity = new ResponseEntity((java.lang.Object)null, HttpStatus.OK);
        when(restTemplate.exchange(eq(backendBaseUrl + "/patients"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getPatients(jwtToken);
        assertTrue(result.isEmpty());
    }

    @Test
    void getPatients_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.getPatients(jwtToken));
    }

    @Test
    void createPatient_Success() {
        Map<String, Object> patient = Collections.singletonMap("name", "John");
        when(restTemplate.postForObject(eq(backendBaseUrl + "/patients"), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(patient);

        Map<String, Object> result = backendService.createPatient(jwtToken, patient);
        assertNotNull(result);
        assertEquals("John", result.get("name"));
    }

    @Test
    void createPatient_Error() {
        Map<String, Object> patient = Collections.singletonMap("name", "John");
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.postForObject(anyString(), any(HttpEntity.class), eq(Map.class))).thenThrow(ex);

        assertThrows(HttpStatusCodeException.class, () -> backendService.createPatient(jwtToken, patient));
    }

    @Test
    void getAppointments_Success() {
        Map<String, Object>[] mockResponse = new Map[]{Collections.singletonMap("date", "2026-05-02")};
        ResponseEntity<Map[]> responseEntity = new ResponseEntity<>(mockResponse, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/appointments"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getAppointments(jwtToken);
        assertEquals(1, result.size());
    }

    @Test
    void getAppointments_NullBody() {
        ResponseEntity<Map[]> responseEntity = new ResponseEntity((java.lang.Object)null, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getAppointments(jwtToken);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAppointments_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.getAppointments(jwtToken));
    }

    @Test
    void createAppointment_Success() {
        Map<String, Object> appointment = Collections.singletonMap("date", "2026-05-02");
        when(restTemplate.postForObject(eq(backendBaseUrl + "/appointments"), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(appointment);

        Map<String, Object> result = backendService.createAppointment(jwtToken, appointment);
        assertNotNull(result);
    }

    @Test
    void createAppointment_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.postForObject(anyString(), any(HttpEntity.class), eq(Map.class))).thenThrow(ex);

        assertThrows(HttpStatusCodeException.class, () -> backendService.createAppointment(jwtToken, Collections.emptyMap()));
    }

    @Test
    void getPets_Success() {
        Map<String, Object>[] mockResponse = new Map[]{Collections.singletonMap("name", "Buddy")};
        ResponseEntity<Map[]> responseEntity = new ResponseEntity<>(mockResponse, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/pets"), eq(HttpMethod.GET), isNull(), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getPets();
        assertEquals(1, result.size());
    }

    @Test
    void getPets_NullBody() {
        ResponseEntity<Map[]> responseEntity = new ResponseEntity((java.lang.Object)null, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getPets();
        assertTrue(result.isEmpty());
    }

    @Test
    void getPets_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), eq(Map[].class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.getPets());
    }

    @Test
    void getAvailablePets_Success() {
        Map<String, Object>[] mockResponse = new Map[]{Collections.singletonMap("name", "Buddy")};
        ResponseEntity<Map[]> responseEntity = new ResponseEntity<>(mockResponse, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/pets/available"), eq(HttpMethod.GET), isNull(), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getAvailablePets();
        assertEquals(1, result.size());
    }

    @Test
    void getAvailablePets_NullBody() {
        ResponseEntity<Map[]> responseEntity = new ResponseEntity((java.lang.Object)null, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getAvailablePets();
        assertTrue(result.isEmpty());
    }

    @Test
    void getAvailablePets_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), eq(Map[].class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.getAvailablePets());
    }

    @Test
    void searchPets_Success() {
        Map<String, Object>[] mockResponse = new Map[]{Collections.singletonMap("name", "Buddy")};
        ResponseEntity<Map[]> responseEntity = new ResponseEntity<>(mockResponse, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.searchPets("Dog", "M", "NY", 3, "Available");
        assertEquals(1, result.size());
    }

    @Test
    void searchPets_NullBody() {
        ResponseEntity<Map[]> responseEntity = new ResponseEntity((java.lang.Object)null, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.searchPets(null, null, null, null, null);
        assertTrue(result.isEmpty());
    }

    @Test
    void searchPets_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), isNull(), eq(Map[].class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.searchPets(null, null, null, null, null));
    }

    @Test
    void createPet_Success() {
        Map<String, Object> pet = Collections.singletonMap("name", "Buddy");
        when(restTemplate.postForObject(eq(backendBaseUrl + "/pets"), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(pet);

        Map<String, Object> result = backendService.createPet(jwtToken, pet);
        assertNotNull(result);
    }

    @Test
    void createPet_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.postForObject(anyString(), any(HttpEntity.class), eq(Map.class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.createPet(jwtToken, Collections.emptyMap()));
    }

    @Test
    void updatePet_Success() {
        Map<String, Object> pet = Collections.singletonMap("name", "Buddy");
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(pet, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/pets/1"), eq(HttpMethod.PUT), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        Map<String, Object> result = backendService.updatePet(jwtToken, 1, pet);
        assertNotNull(result);
    }

    @Test
    void updatePet_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.PUT), any(HttpEntity.class), eq(Map.class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.updatePet(jwtToken, 1, Collections.emptyMap()));
    }

    @Test
    void deletePet_Success() {
        Map<String, Object> responseMap = Collections.singletonMap("deleted", true);
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(responseMap, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/pets/1"), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        Map<String, Object> result = backendService.deletePet(jwtToken, 1);
        assertNotNull(result);
    }

    @Test
    void deletePet_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Map.class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.deletePet(jwtToken, 1));
    }

    @Test
    void getInvoices_Success() {
        Map<String, Object>[] mockResponse = new Map[]{Collections.singletonMap("id", 100)};
        ResponseEntity<Map[]> responseEntity = new ResponseEntity<>(mockResponse, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/invoices"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getInvoices(jwtToken);
        assertEquals(1, result.size());
    }

    @Test
    void getInvoices_NullBody() {
        ResponseEntity<Map[]> responseEntity = new ResponseEntity((java.lang.Object)null, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class)))
                .thenReturn(responseEntity);

        List<Map<String, Object>> result = backendService.getInvoices(jwtToken);
        assertTrue(result.isEmpty());
    }

    @Test
    void getInvoices_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map[].class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.getInvoices(jwtToken));
    }

    @Test
    void getInvoiceById_Success() {
        Map<String, Object> invoice = Collections.singletonMap("id", 100);
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(invoice, HttpStatus.OK);

        when(restTemplate.exchange(eq(backendBaseUrl + "/invoices/100"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(responseEntity);

        Map<String, Object> result = backendService.getInvoiceById(jwtToken, 100L);
        assertNotNull(result);
    }

    @Test
    void getInvoiceById_Error() {
        HttpStatusCodeException ex = mock(HttpStatusCodeException.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class))).thenThrow(ex);
        assertThrows(HttpStatusCodeException.class, () -> backendService.getInvoiceById(jwtToken, 100L));
    }
}