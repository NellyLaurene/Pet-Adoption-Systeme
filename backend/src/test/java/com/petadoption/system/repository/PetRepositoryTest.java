package com.petadoption.system.repository;

import com.petadoption.system.model.Pet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PetRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PetRepository petRepository;

    private Pet testPet;

    @BeforeEach
    void setUp() {
        testPet = new Pet();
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
    void testSaveAndFindPet() {
        // Act
        Pet savedPet = entityManager.persistAndFlush(testPet);

        // Assert
        assertNotNull(savedPet.getId());
        Pet foundPet = petRepository.findById(savedPet.getId()).orElse(null);
        assertNotNull(foundPet);
        assertEquals("Buddy", foundPet.getName());
        assertEquals(Pet.PetType.DOG, foundPet.getType());
    }

    @Test
    void testFindByStatus() {
        // Arrange
        entityManager.persistAndFlush(testPet);

        Pet adoptedPet = new Pet();
        adoptedPet.setName("Max");
        adoptedPet.setType(Pet.PetType.DOG);
        adoptedPet.setBreed("German Shepherd");
        adoptedPet.setAge(4);
        adoptedPet.setGender(Pet.Gender.MALE);
        adoptedPet.setStatus(Pet.Status.ADOPTED);
        entityManager.persistAndFlush(adoptedPet);

        // Act
        List<Pet> availablePets = petRepository.findByStatus(Pet.Status.AVAILABLE);

        // Assert
        assertEquals(1, availablePets.size());
        assertEquals("Buddy", availablePets.get(0).getName());
        assertEquals(Pet.Status.AVAILABLE, availablePets.get(0).getStatus());
    }

    @Test
    void testFindByType() {
        // Arrange
        entityManager.persistAndFlush(testPet);

        Pet cat = new Pet();
        cat.setName("Whiskers");
        cat.setType(Pet.PetType.CAT);
        cat.setBreed("Persian");
        cat.setAge(2);
        cat.setGender(Pet.Gender.FEMALE);
        cat.setStatus(Pet.Status.AVAILABLE);
        entityManager.persistAndFlush(cat);

        // Act
        List<Pet> dogs = petRepository.findByType(Pet.PetType.DOG);

        // Assert
        assertEquals(1, dogs.size());
        assertEquals("Buddy", dogs.get(0).getName());
        assertEquals(Pet.PetType.DOG, dogs.get(0).getType());
    }

    @Test
    void testFindByStatusAndType() {
        // Arrange
        entityManager.persistAndFlush(testPet);

        Pet adoptedDog = new Pet();
        adoptedDog.setName("Rex");
        adoptedDog.setType(Pet.PetType.DOG);
        adoptedDog.setBreed("Husky");
        adoptedDog.setAge(5);
        adoptedDog.setGender(Pet.Gender.MALE);
        adoptedDog.setStatus(Pet.Status.ADOPTED);
        entityManager.persistAndFlush(adoptedDog);

        // Act
        List<Pet> availableDogs = petRepository.findByStatusAndType(Pet.Status.AVAILABLE, Pet.PetType.DOG);

        // Assert
        assertEquals(1, availableDogs.size());
        assertEquals("Buddy", availableDogs.get(0).getName());
    }

    @Test
    void testDeletePet() {
        // Arrange
        Pet savedPet = entityManager.persistAndFlush(testPet);
        Long petId = savedPet.getId();

        // Act
        petRepository.deleteById(petId);
        entityManager.flush();

        // Assert
        assertFalse(petRepository.findById(petId).isPresent());
    }
}
