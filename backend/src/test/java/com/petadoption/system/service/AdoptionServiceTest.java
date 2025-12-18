package com.petadoption.system.service;

import com.petadoption.system.exception.BadRequestException;
import com.petadoption.system.model.AdoptionRequest;
import com.petadoption.system.model.Pet;
import com.petadoption.system.repository.AdoptionRequestRepository;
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
class AdoptionServiceTest {

    @Mock
    private AdoptionRequestRepository adoptionRequestRepository;

    @Mock
    private PetService petService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AdoptionService adoptionService;

    private Pet testPet;
    private AdoptionRequest testRequest;

    @BeforeEach
    void setUp() {
        testPet = new Pet();
        testPet.setId(1L);
        testPet.setName("Buddy");
        testPet.setType(Pet.PetType.DOG);
        testPet.setStatus(Pet.Status.AVAILABLE);

        testRequest = new AdoptionRequest();
        testRequest.setId(1L);
        testRequest.setUserId(1L);
        testRequest.setPetId(1L);
        testRequest.setReason("I love dogs");
        testRequest.setStatus(AdoptionRequest.RequestStatus.PENDING);
    }

    @Test
    void testSubmitRequest_Success() {
        // Arrange
        when(petService.getPetById(1L)).thenReturn(testPet);
        when(adoptionRequestRepository.save(any(AdoptionRequest.class))).thenReturn(testRequest);
        doNothing().when(petService).updatePetStatus(1L, Pet.Status.PENDING);
        doNothing().when(notificationService).createNotification(anyLong(), anyString(), any());

        // Act
        AdoptionRequest result = adoptionService.submitRequest(1L, 1L, "I love dogs");

        // Assert
        assertNotNull(result);
        assertEquals(AdoptionRequest.RequestStatus.PENDING, result.getStatus());
        verify(petService, times(1)).getPetById(1L);
        verify(adoptionRequestRepository, times(1)).save(any(AdoptionRequest.class));
    }

    @Test
    void testSubmitRequest_PetNotAvailable() {
        // Arrange
        testPet.setStatus(Pet.Status.ADOPTED);
        when(petService.getPetById(1L)).thenReturn(testPet);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> {
            adoptionService.submitRequest(1L, 1L, "I love dogs");
        });
    }

    @Test
    void testGetPendingRequests() {
        // Arrange
        List<AdoptionRequest> requests = Arrays.asList(testRequest);
        when(adoptionRequestRepository.findByStatus(AdoptionRequest.RequestStatus.PENDING))
                .thenReturn(requests);

        // Act
        List<AdoptionRequest> result = adoptionService.getPendingRequests();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(adoptionRequestRepository, times(1))
                .findByStatus(AdoptionRequest.RequestStatus.PENDING);
    }

    @Test
    void testApproveRequest_Success() {
        // Arrange
        when(adoptionRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
        when(adoptionRequestRepository.save(any(AdoptionRequest.class))).thenReturn(testRequest);
        when(petService.getPetById(1L)).thenReturn(testPet);
        doNothing().when(petService).updatePetStatus(1L, Pet.Status.ADOPTED);
        doNothing().when(notificationService).createNotification(anyLong(), anyString(), any());

        // Act
        AdoptionRequest result = adoptionService.approveRequest(1L, "Approved!");

        // Assert
        assertNotNull(result);
        verify(petService, times(1)).updatePetStatus(1L, Pet.Status.ADOPTED);
        verify(adoptionRequestRepository, times(1)).save(any(AdoptionRequest.class));
    }

    @Test
    void testApproveRequest_AlreadyProcessed() {
        // Arrange
        testRequest.setStatus(AdoptionRequest.RequestStatus.APPROVED);
        when(adoptionRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));

        // Act & Assert
        assertThrows(BadRequestException.class, () -> {
            adoptionService.approveRequest(1L, "Approved!");
        });
    }

    @Test
    void testRejectRequest_Success() {
        // Arrange
        when(adoptionRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
        when(adoptionRequestRepository.save(any(AdoptionRequest.class))).thenReturn(testRequest);
        when(petService.getPetById(1L)).thenReturn(testPet);
        doNothing().when(petService).updatePetStatus(1L, Pet.Status.AVAILABLE);
        doNothing().when(notificationService).createNotification(anyLong(), anyString(), any());

        // Act
        AdoptionRequest result = adoptionService.rejectRequest(1L, "Not suitable");

        // Assert
        assertNotNull(result);
        verify(petService, times(1)).updatePetStatus(1L, Pet.Status.AVAILABLE);
        verify(adoptionRequestRepository, times(1)).save(any(AdoptionRequest.class));
    }
}
