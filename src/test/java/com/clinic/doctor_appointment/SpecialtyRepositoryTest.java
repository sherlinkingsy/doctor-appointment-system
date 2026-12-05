package com.clinic.doctor_appointment;

import com.clinic.doctor_appointment.model.Specialty;
import com.clinic.doctor_appointment.repository.SpecialtyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class SpecialtyRepositoryTest {

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Test
    void saveAndFindByName() {
        Specialty saved = specialtyRepository.save(new Specialty("Test Specialty"));

        assertNotNull(saved.getId());
        assertTrue(specialtyRepository.findByName("Test Specialty").isPresent());
        assertEquals("Test Specialty", specialtyRepository.findByName("Test Specialty").get().getName());
    }

    @Test
    void existsByNameReturnsFalseForUnknown() {
        assertEquals(false, specialtyRepository.existsByName("Does Not Exist"));
    }
}
