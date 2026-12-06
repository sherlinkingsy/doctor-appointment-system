package com.clinic.doctor_appointment.service;

import com.clinic.doctor_appointment.dto.SymptomForm;
import com.clinic.doctor_appointment.exception.ResourceNotFoundException;
import com.clinic.doctor_appointment.model.Specialty;
import com.clinic.doctor_appointment.model.Symptom;
import com.clinic.doctor_appointment.repository.SpecialtyRepository;
import com.clinic.doctor_appointment.repository.SymptomRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SymptomService {

    private final SymptomRepository symptomRepository;
    private final SpecialtyRepository specialtyRepository;

    public SymptomService(SymptomRepository symptomRepository,
                          SpecialtyRepository specialtyRepository) {
        this.symptomRepository = symptomRepository;
        this.specialtyRepository = specialtyRepository;
    }

    public List<Symptom> findAll() {
        return symptomRepository.findAll(Sort.by("name"));
    }

    public Symptom getById(Long id) {
        return symptomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Symptom " + id + " was not found"));
    }

    public boolean nameTaken(String name, Long excludeId) {
        Optional<Symptom> existing = symptomRepository.findByName(name.trim());
        return existing.isPresent()
                && (excludeId == null || !existing.get().getId().equals(excludeId));
    }

    @Transactional(readOnly = true)
    public SymptomForm toForm(Long id) {
        Symptom symptom = getById(id);
        SymptomForm form = new SymptomForm();
        form.setName(symptom.getName());
        form.setBaseWeight(symptom.getBaseWeight());
        form.setRedFlag(symptom.isRedFlag());
        for (Specialty specialty : symptom.getSpecialties()) {
            form.getSpecialtyIds().add(specialty.getId());
        }
        return form;
    }

    public void create(SymptomForm form) {
        Symptom symptom = new Symptom();
        apply(symptom, form);
        symptomRepository.save(symptom);
    }

    public void update(Long id, SymptomForm form) {
        Symptom symptom = getById(id);
        apply(symptom, form);
        symptomRepository.save(symptom);
    }

    public void delete(Long id) {
        getById(id);
        symptomRepository.deleteById(id);
    }

    private void apply(Symptom symptom, SymptomForm form) {
        symptom.setName(form.getName().trim());
        symptom.setBaseWeight(form.getBaseWeight());
        symptom.setRedFlag(form.isRedFlag());

        Set<Specialty> specialties = new HashSet<>();
        if (form.getSpecialtyIds() != null && !form.getSpecialtyIds().isEmpty()) {
            specialties.addAll(specialtyRepository.findAllById(form.getSpecialtyIds()));
        }
        symptom.setSpecialties(specialties);
    }
}