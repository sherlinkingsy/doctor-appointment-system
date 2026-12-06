package com.clinic.doctor_appointment.service;

import com.clinic.doctor_appointment.exception.ResourceNotFoundException;
import com.clinic.doctor_appointment.model.Specialty;
import com.clinic.doctor_appointment.repository.SpecialtyRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SpecialtyService {

    private final SpecialtyRepository specialtyRepository;

    public SpecialtyService(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    public List<Specialty> findAll() {
        return specialtyRepository.findAll(Sort.by("name"));
    }

    public Specialty getById(Long id) {
        return specialtyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialty " + id + " was not found"));
    }

    public boolean nameTaken(String name, Long excludeId) {
        Optional<Specialty> existing = specialtyRepository.findByName(name.trim());
        return existing.isPresent()
                && (excludeId == null || !existing.get().getId().equals(excludeId));
    }

    public void create(String name) {
        specialtyRepository.save(new Specialty(name.trim()));
    }

    public void update(Long id, String name) {
        Specialty specialty = getById(id);
        specialty.setName(name.trim());
        specialtyRepository.save(specialty);
    }

    public void delete(Long id) {
        getById(id);
        specialtyRepository.deleteById(id);
    }
}