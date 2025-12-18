package com.petadoption.system.service;

import com.petadoption.system.exception.ResourceNotFoundException;
import com.petadoption.system.model.Pet;
import com.petadoption.system.repository.PetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private PetService petService;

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
    void testGetAllPets() {
        // Arrange
        List<Pet> pets = Arrays.asList(testPet);
        when(petRepository.findAll()).thenReturn(pets);

        // Act
        List<Pet> result = petService.getAllPets();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Buddy", result.get(0).getName());
        verify(petRepository, times(1)).findAll();
    }

    @Test
    void testGetPetById_Success() {
        // Arrange
        when(petRepository.findById(1L)).thenReturn(Optional.of(testPet));

        // Act
        Pet result = petService.getPetById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Buddy", result.getName());
        assertEquals(Pet.PetType.DOG, result.getType());
        verify(petRepository, times(1)).findById(1L);
    }

    @Test
    void testGetPetById_NotFound() {
        // Arrange
        when(petRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            petService.getPetById(999L);
        });
        verify(petRepository, times(1)).findById(999L);
    }

    @Test
    void testAddPet() {
        // Arrange
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);

        // Act
        Pet result = petService.addPet(testPet);

        // Assert
        assertNotNull(result);
        assertEquals("Buddy", result.getName());
        verify(petRepository, times(1)).save(testPet);
    }

    @Test
    void testUpdatePet_Success() {
        // Arrange
        Pet updatedPet = new Pet();
        updatedPet.setName("Max");
        updatedPet.setType(Pet.PetType.DOG);
        updatedPet.setBreed("German Shepherd");
        updatedPet.setAge(4);
        updatedPet.setGender(Pet.Gender.MALE);
        updatedPet.setStatus(Pet.Status.AVAILABLE);

        when(petRepository.findById(1L)).thenReturn(Optional.of(testPet));
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);

        // Act
        Pet result = petService.updatePet(1L, updatedPet);

        // Assert
        assertNotNull(result);
        verify(petRepository, times(1)).findById(1L);
        verify(petRepository, times(1)).save(any(Pet.class));
    }

    @Test
    void testDeletePet() {
        // Arrange
        when(petRepository.findById(1L)).thenReturn(Optional.of(testPet));
        doNothing().when(petRepository).delete(testPet);

        // Act
        petService.deletePet(1L);

        // Assert
        verify(petRepository, times(1)).findById(1L);
        verify(petRepository, times(1)).delete(testPet);
    }

    @Test
    void testGetAvailablePets() {
        // Arrange
        List<Pet> pets = Arrays.asList(testPet);
        when(petRepository.findByStatus(Pet.Status.AVAILABLE)).thenReturn(pets);

        // Act
        List<Pet> result = petService.getAvailablePets();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Pet.Status.AVAILABLE, result.get(0).getStatus());
        verify(petRepository, times(1)).findByStatus(Pet.Status.AVAILABLE);
    }

    @Test
    void testUpdatePetStatus() {
        // Arrange
        when(petRepository.findById(1L)).thenReturn(Optional.of(testPet));
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);

        // Act
        petService.updatePetStatus(1L, Pet.Status.ADOPTED);

        // Assert
        verify(petRepository, times(1)).findById(1L);
        verify(petRepository, times(1)).save(testPet);
    }
}
