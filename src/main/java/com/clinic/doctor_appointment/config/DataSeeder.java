package com.clinic.doctor_appointment.config;

import com.clinic.doctor_appointment.model.Specialty;
import com.clinic.doctor_appointment.repository.SpecialtyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final SpecialtyRepository specialtyRepository;

    public DataSeeder(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    @Override
    public void run(String... args) {
        if (specialtyRepository.count() == 0) {
            specialtyRepository.saveAll(List.of(
                    new Specialty("General Medicine"),
                    new Specialty("Cardiology"),
                    new Specialty("Dermatology"),
                    new Specialty("Orthopedics"),
                    new Specialty("Pediatrics"),
                    new Specialty("ENT")
            ));
            System.out.println("Seeded specialties");
        }
    }
}