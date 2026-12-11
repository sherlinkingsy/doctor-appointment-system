package com.clinic.doctor_appointment.config;

import com.clinic.doctor_appointment.model.Role;
import com.clinic.doctor_appointment.model.Specialty;
import com.clinic.doctor_appointment.model.User;
import com.clinic.doctor_appointment.repository.SpecialtyRepository;
import com.clinic.doctor_appointment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class DataSeeder implements CommandLineRunner {

    private final SpecialtyRepository specialtyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(SpecialtyRepository specialtyRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.admin.email:}") String adminEmail,
                      @Value("${app.admin.password:}") String adminPassword) {
        this.specialtyRepository = specialtyRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        seedSpecialties();
        seedAdmin();
    }

    private void seedSpecialties() {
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

    private void seedAdmin() {
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            System.out.println("No admin configured (set app.admin.email and app.admin.password)");
            return;
        }
        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User admin = new User();
        admin.setName("Administrator");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
        System.out.println("Created admin account: " + email);
    }
}