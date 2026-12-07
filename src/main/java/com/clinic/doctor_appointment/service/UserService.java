package com.clinic.doctor_appointment.service;

import com.clinic.doctor_appointment.dto.RegisterForm;
import com.clinic.doctor_appointment.model.Role;
import com.clinic.doctor_appointment.model.User;
import com.clinic.doctor_appointment.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailTaken(String email) {
        return userRepository.existsByEmail(normalize(email));
    }

    public User registerPatient(RegisterForm form) {
        User user = new User();
        user.setName(form.getName().trim());
        user.setEmail(normalize(form.getEmail()));
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.PATIENT);
        user.setAge(form.getAge());
        user.setGender(blankToNull(form.getGender()));
        user.setPhone(blankToNull(form.getPhone()));
        return userRepository.save(user);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}