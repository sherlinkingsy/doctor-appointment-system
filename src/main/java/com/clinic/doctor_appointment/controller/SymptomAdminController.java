package com.clinic.doctor_appointment.controller;

import com.clinic.doctor_appointment.dto.SymptomForm;
import com.clinic.doctor_appointment.model.Specialty;
import com.clinic.doctor_appointment.service.SpecialtyService;
import com.clinic.doctor_appointment.service.SymptomService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/symptoms")
public class SymptomAdminController {

    private final SymptomService symptomService;
    private final SpecialtyService specialtyService;

    public SymptomAdminController(SymptomService symptomService,
                                  SpecialtyService specialtyService) {
        this.symptomService = symptomService;
        this.specialtyService = specialtyService;
    }

    @ModelAttribute("allSpecialties")
    public List<Specialty> allSpecialties() {
        return specialtyService.findAll();
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("symptoms", symptomService.findAll());
        return "admin/symptom-list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("symptomForm", new SymptomForm());
        model.addAttribute("formTitle", "Add symptom");
        model.addAttribute("formAction", "/admin/symptoms");
        return "admin/symptom-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("symptomForm") SymptomForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!result.hasFieldErrors("name") && symptomService.nameTaken(form.getName(), null)) {
            result.rejectValue("name", "duplicate", "A symptom with this name already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Add symptom");
            model.addAttribute("formAction", "/admin/symptoms");
            return "admin/symptom-form";
        }
        symptomService.create(form);
        redirectAttributes.addFlashAttribute("success", "Symptom added");
        return "redirect:/admin/symptoms";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("symptomForm", symptomService.toForm(id));
        model.addAttribute("formTitle", "Edit symptom");
        model.addAttribute("formAction", "/admin/symptoms/" + id);
        return "admin/symptom-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("symptomForm") SymptomForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        symptomService.getById(id);
        if (!result.hasFieldErrors("name") && symptomService.nameTaken(form.getName(), id)) {
            result.rejectValue("name", "duplicate", "A symptom with this name already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Edit symptom");
            model.addAttribute("formAction", "/admin/symptoms/" + id);
            return "admin/symptom-form";
        }
        symptomService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "Symptom updated");
        return "redirect:/admin/symptoms";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            symptomService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Symptom deleted");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot delete: this symptom is already used in appointments");
        }
        return "redirect:/admin/symptoms";
    }
}
