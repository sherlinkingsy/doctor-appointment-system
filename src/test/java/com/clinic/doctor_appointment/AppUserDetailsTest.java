package com.clinic.doctor_appointment;

import com.clinic.doctor_appointment.model.Role;
import com.clinic.doctor_appointment.model.User;
import com.clinic.doctor_appointment.security.AppUserDetails;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppUserDetailsTest {

    private User userWithRole(Role role) {
        User user = new User();
        user.setId(1L);
        user.setName("Asha");
        user.setEmail("asha@mail.com");
        user.setPasswordHash("stored-hash");
        user.setRole(role);
        return user;
    }

    @Test
    void adminGetsRoleAdminAuthority() {
        AppUserDetails details = new AppUserDetails(userWithRole(Role.ADMIN));

        assertEquals(1, details.getAuthorities().size());
        assertEquals("ROLE_ADMIN", details.getAuthorities().iterator().next().getAuthority());
        assertTrue(details.isAdmin());
        assertFalse(details.isPatient());
    }

    @Test
    void patientGetsRolePatientAuthority() {
        AppUserDetails details = new AppUserDetails(userWithRole(Role.PATIENT));

        assertEquals("ROLE_PATIENT", details.getAuthorities().iterator().next().getAuthority());
        assertTrue(details.isPatient());
        assertFalse(details.isDoctor());
    }

    @Test
    void usernameIsEmailAndPasswordIsTheStoredHash() {
        AppUserDetails details = new AppUserDetails(userWithRole(Role.DOCTOR));

        assertEquals("asha@mail.com", details.getUsername());
        assertEquals("stored-hash", details.getPassword());
        assertEquals(1L, details.getId());
    }

    @Test
    void accountIsAlwaysEnabled() {
        AppUserDetails details = new AppUserDetails(userWithRole(Role.PATIENT));

        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonLocked());
    }
}