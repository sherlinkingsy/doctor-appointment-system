package com.clinic.doctor_appointment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/admin")
    public String adminHome() {
        return "admin/dashboard";
    }

    @GetMapping("/doctor")
    public String doctorHome() {
        return "doctor/dashboard";
    }

    @GetMapping("/patient")
    public String patientHome() {
        return "patient/dashboard";
    }
}