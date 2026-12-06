package com.clinic.doctor_appointment.controller;

import com.clinic.doctor_appointment.dto.SpecialtyForm;
import com.clinic.doctor_appointment.model.Specialty;
import com.clinic.doctor_appointment.service.SpecialtyService;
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

@Controller
@RequestMapping("/admin/specialties")
public class SpecialtyAdminController {

    private final SpecialtyService specialtyService;

    public SpecialtyAdminController(SpecialtyService specialtyService) {
        this.specialtyService = specialtyService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("specialties", specialtyService.findAll());
        return "admin/specialty-list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("specialtyForm", new SpecialtyForm());
        model.addAttribute("formTitle", "Add specialty");
        model.addAttribute("formAction", "/admin/specialties");
        return "admin/specialty-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("specialtyForm") SpecialtyForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!result.hasFieldErrors("name") && specialtyService.nameTaken(form.getName(), null)) {
            result.rejectValue("name", "duplicate", "A specialty with this name already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Add specialty");
            model.addAttribute("formAction", "/admin/specialties");
            return "admin/specialty-form";
        }
        specialtyService.create(form.getName());
        redirectAttributes.addFlashAttribute("success", "Specialty added");
        return "redirect:/admin/specialties";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Specialty specialty = specialtyService.getById(id);
        SpecialtyForm form = new SpecialtyForm();
        form.setName(specialty.getName());
        model.addAttribute("specialtyForm", form);
        model.addAttribute("formTitle", "Edit specialty");
        model.addAttribute("formAction", "/admin/specialties/" + id);
        return "admin/specialty-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("specialtyForm") SpecialtyForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        specialtyService.getById(id);
        if (!result.hasFieldErrors("name") && specialtyService.nameTaken(form.getName(), id)) {
            result.rejectValue("name", "duplicate", "A specialty with this name already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("formTitle", "Edit specialty");
            model.addAttribute("formAction", "/admin/specialties/" + id);
            return "admin/specialty-form";
        }
        specialtyService.update(id, form.getName());
        redirectAttributes.addFlashAttribute("success", "Specialty updated");
        return "redirect:/admin/specialties";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            specialtyService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Specialty deleted");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot delete: this specialty is still used by doctors or symptoms");
        }
        return "redirect:/admin/specialties";
    }
}