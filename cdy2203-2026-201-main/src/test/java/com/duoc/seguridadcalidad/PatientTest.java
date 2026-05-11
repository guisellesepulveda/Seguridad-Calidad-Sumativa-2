package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PatientTest {

    @Test
    public void testPatientConstructorAndGetters() {
        // Arrange & Act
        Patient patient = new Patient(1L, "Fluffy", "Dog", "Poodle", 3, "John Doe");

        // Assert
        Assertions.assertEquals(1L, patient.getId());
        Assertions.assertEquals("Fluffy", patient.getName());
        Assertions.assertEquals("Dog", patient.getSpecies());
        Assertions.assertEquals("Poodle", patient.getBreed());
        Assertions.assertEquals(3, patient.getAge());
        Assertions.assertEquals("John Doe", patient.getOwner());
    }

    @Test
    public void testPatientSetters() {
        // Arrange
        Patient patient = new Patient();

        // Act
        patient.setId(2L);
        patient.setName("Whiskers");
        patient.setSpecies("Cat");
        patient.setBreed("Siamese");
        patient.setAge(5);
        patient.setOwner("Jane Doe");

        // Assert
        Assertions.assertEquals(2L, patient.getId());
        Assertions.assertEquals("Whiskers", patient.getName());
        Assertions.assertEquals("Cat", patient.getSpecies());
        Assertions.assertEquals("Siamese", patient.getBreed());
        Assertions.assertEquals(5, patient.getAge());
        Assertions.assertEquals("Jane Doe", patient.getOwner());
    }
}
