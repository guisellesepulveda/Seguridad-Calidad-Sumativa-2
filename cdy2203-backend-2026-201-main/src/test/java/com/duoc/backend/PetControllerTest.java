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
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = PetController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetRepository petRepository;

    @MockitoBean
    private UserService userService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testCreatePet_Success() throws Exception {
        Pet pet = new Pet();
        pet.setName("Rex");
        pet.setSpecies("Dog");

        Mockito.when(petRepository.save(any(Pet.class))).thenReturn(pet);

        mockMvc.perform(post("/pets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pet)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Rex"));
    }

    @Test
    void testGetAllPets() throws Exception {
        Pet pet = new Pet();
        pet.setName("Rex");
        
        Mockito.when(petRepository.findAll()).thenReturn(Arrays.asList(pet));

        mockMvc.perform(get("/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Rex"));
    }

    @Test
    void testGetAvailablePets() throws Exception {
        Pet pet = new Pet();
        pet.setName("Rex");
        pet.setStatus("available");

        Mockito.when(petRepository.findByStatus("available")).thenReturn(Arrays.asList(pet));

        mockMvc.perform(get("/pets/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("available"));
    }

    @Test
    void testGetPetById_Found() throws Exception {
        Pet pet = new Pet();
        pet.setId(1);
        pet.setName("Rex");

        Mockito.when(petRepository.findById(1)).thenReturn(Optional.of(pet));

        mockMvc.perform(get("/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rex"));
    }

    @Test
    void testGetPetById_NotFound() throws Exception {
        Mockito.when(petRepository.findById(anyInt())).thenReturn(Optional.empty());

        mockMvc.perform(get("/pets/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeletePet_Success() throws Exception {
        Pet pet = new Pet();
        pet.setId(1);

        Mockito.when(petRepository.findById(1)).thenReturn(Optional.of(pet));

        mockMvc.perform(delete("/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Mascota eliminada exitosamente"));
    }

    @Test
    void testDeletePet_NotFound() throws Exception {
        Mockito.when(petRepository.findById(anyInt())).thenReturn(Optional.empty());

        mockMvc.perform(delete("/pets/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdatePet_Success() throws Exception {
        Pet existing = new Pet();
        existing.setId(1);
        existing.setName("Rex");
        existing.setSpecies("Dog");

        Pet update = new Pet();
        update.setName("Max");

        Mockito.when(petRepository.findById(1)).thenReturn(Optional.of(existing));
        Mockito.when(petRepository.save(any(Pet.class))).thenReturn(existing);

        mockMvc.perform(put("/pets/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdatePet_NotFound() throws Exception {
        Mockito.when(petRepository.findById(anyInt())).thenReturn(Optional.empty());

        Pet update = new Pet();
        update.setName("Max");

        mockMvc.perform(put("/pets/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSearchPets_NoParams() throws Exception {
        Pet pet = new Pet();
        pet.setName("Rex");
        pet.setStatus("available");

        Mockito.when(petRepository.findByStatus("available")).thenReturn(Arrays.asList(pet));

        mockMvc.perform(get("/pets/search"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_BySpecies() throws Exception {
        Pet pet = new Pet();
        pet.setSpecies("Dog");

        Mockito.when(petRepository.findBySpeciesAndStatus("Dog", "available")).thenReturn(Arrays.asList(pet));

        mockMvc.perform(get("/pets/search").param("species", "Dog"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_ByGender() throws Exception {
        Mockito.when(petRepository.findByGenderAndStatus("male", "available")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search").param("gender", "male"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_ByLocation() throws Exception {
        Mockito.when(petRepository.findByLocationAndStatus("Santiago", "available")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search").param("location", "Santiago"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_ByAge() throws Exception {
        Mockito.when(petRepository.findByAgeAndStatus(3, "available")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search").param("age", "3"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_BySpeciesAndGender() throws Exception {
        Mockito.when(petRepository.findBySpeciesAndGenderAndStatus("Dog", "male", "available"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search").param("species", "Dog").param("gender", "male"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_BySpeciesAndLocation() throws Exception {
        Mockito.when(petRepository.findBySpeciesAndLocationAndStatus("Dog", "Santiago", "available"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search").param("species", "Dog").param("location", "Santiago"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_BySpeciesAndAge() throws Exception {
        Mockito.when(petRepository.findBySpeciesAndAgeAndStatus("Dog", 3, "available"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search").param("species", "Dog").param("age", "3"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_ByGenderAndLocation() throws Exception {
        Mockito.when(petRepository.findByGenderAndLocationAndStatus("male", "Santiago", "available"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search").param("gender", "male").param("location", "Santiago"))
                .andExpect(status().isOk());
    }

    @Test
    void testSearchPets_AllParams() throws Exception {
        Mockito.when(petRepository.findBySpeciesAndGenderAndLocationAndAgeAndStatus(
                "Dog", "male", "Santiago", 3, "available")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/pets/search")
                .param("species", "Dog")
                .param("gender", "male")
                .param("location", "Santiago")
                .param("age", "3"))
                .andExpect(status().isOk());
    }
}