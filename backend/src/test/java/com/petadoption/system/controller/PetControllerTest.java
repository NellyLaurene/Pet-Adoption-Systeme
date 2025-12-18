package com.petadoption.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petadoption.system.model.Pet;
import com.petadoption.system.service.PetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PetController.class)
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PetService petService;

    @Autowired
    private ObjectMapper objectMapper;

    private Pet testPet;

    @BeforeEach
    void setUp() {
        testPet = new Pet();
        testPet.setId(1L);
        testPet.setName("Buddy");
        testPet.setType(Pet.PetType.DOG);
        testPet.setBreed("Golden Retriever");
        testPet.setAge(3);
        testPet.setGender(Pet.Gender.MALE);
        testPet.setStatus(Pet.Status.AVAILABLE);
        testPet.setHealthStatus("Healthy");
        testPet.setDescription("Friendly dog");
        testPet.setImageUrl("dog1.png");
    }

    @Test
    void testGetAllPets() throws Exception {
        // Arrange
        List<Pet> pets = Arrays.asList(testPet);
        when(petService.getAllPets()).thenReturn(pets);

        // Act & Assert
        mockMvc.perform(get("/api/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("Buddy"))
                .andExpect(jsonPath("$.data[0].type").value("DOG"));
    }

    @Test
    void testGetPetById() throws Exception {
        // Arrange
        when(petService.getPetById(1L)).thenReturn(testPet);

        // Act & Assert
        mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Buddy"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void testAddPet() throws Exception {
        // Arrange
        when(petService.addPet(any(Pet.class))).thenReturn(testPet);

        // Act & Assert
        mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPet)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Buddy"));
    }

    @Test
    void testUpdatePet() throws Exception {
        // Arrange
        when(petService.updatePet(eq(1L), any(Pet.class))).thenReturn(testPet);

        // Act & Assert
        mockMvc.perform(put("/api/pets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPet)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Buddy"));
    }

    @Test
    void testDeletePet() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Pet deleted successfully"));
    }

    @Test
    void testGetAvailablePets() throws Exception {
        // Arrange
        List<Pet> pets = Arrays.asList(testPet);
        when(petService.getAvailablePets()).thenReturn(pets);

        // Act & Assert
        mockMvc.perform(get("/api/pets/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].status").value("AVAILABLE"));
    }
}
