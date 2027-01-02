package com.manacommunity.health.legacy.controller;

import com.manacommunity.health.legacy.dto.HealthDoctorAdminDtos.AddDoctorRequest;
import com.manacommunity.health.legacy.dto.HealthDoctorAdminDtos.DoctorAdminView;
import com.manacommunity.health.legacy.dto.HealthDoctorAdminDtos.DoctorHoursRequest;
import com.manacommunity.health.legacy.dto.HealthDtos.AppointmentDto;
import com.manacommunity.health.legacy.dto.HealthDtos.BookAppointmentRequest;
import com.manacommunity.health.legacy.dto.HealthDtos.DoctorDto;
import com.manacommunity.health.legacy.enums.HealthEnums.AppointmentStatus;
import com.manacommunity.health.legacy.service.HealthDoctorService;
import com.manacommunity.health.legacy.support.HealthLoggedInUserService;
import com.manacommunity.health.legacy.support.TenantSupport;
import com.manacommunity.common.user.security.UserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Real doctors, their free slots, and the appointments they confirm and complete. */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class HealthDoctorController {

    private static final String SOCIETY_ADMIN = "hasAnyRole('SUPER_ADMIN', 'ADMIN', 'COMMUNITY_ADMIN')";

    private final HealthDoctorService doctorService;
    private final HealthLoggedInUserService loggedInUserService;

    public record StatusRequest(@NotNull(message = "Choose a status.") AppointmentStatus status, String reason) {}

    @GetMapping("/doctors")
    public List<DoctorDto> getDoctors() {
        return doctorService.getDoctors(TenantSupport.requireCommunityId());
    }

    @PostMapping("/appointments")
    public AppointmentDto book(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody BookAppointmentRequest request) {
        return doctorService.book(TenantSupport.requireCommunityId(), loggedInUserService.resolve(principal), request);
    }

    @GetMapping("/doctor/appointments")
    public List<AppointmentDto> getMyPatients(@AuthenticationPrincipal UserPrincipal principal) {
        return doctorService.getMyPatients(TenantSupport.requireCommunityId(), principal.getId());
    }

    @PutMapping("/doctor/appointments/{uuid}/status")
    public AppointmentDto updateStatus(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID uuid, @Valid @RequestBody StatusRequest request) {
        return doctorService.updateStatus(TenantSupport.requireCommunityId(), principal.getId(), uuid, request.status(), request.reason());
    }

    @GetMapping("/admin/doctors")
    @PreAuthorize(SOCIETY_ADMIN)
    public List<DoctorAdminView> getDoctorsForAdmin() {
        return doctorService.getDoctorsForAdmin(TenantSupport.requireCommunityId());
    }

    @PostMapping("/admin/doctors")
    @PreAuthorize(SOCIETY_ADMIN)
    public DoctorAdminView addDoctor(@Valid @RequestBody AddDoctorRequest request) {
        return doctorService.addDoctor(TenantSupport.requireCommunityId(), request);
    }

    public record VerifiedRequest(Boolean verified) {}

    @PutMapping("/admin/doctors/{doctorId}/verified")
    @PreAuthorize(SOCIETY_ADMIN)
    public DoctorAdminView setVerified(@PathVariable Long doctorId, @RequestParam(required = false) Boolean verified,
                                       @RequestBody(required = false) VerifiedRequest body) {
        // The Healthcare portal sends it in the body, older apps in the address.
        Boolean chosen = verified != null ? verified : body != null ? body.verified() : null;
        if (chosen == null) {
            throw new IllegalArgumentException("Say whether the doctor is verified.");
        }
        return doctorService.setVerified(TenantSupport.requireCommunityId(), doctorId, chosen);
    }

    @PutMapping("/admin/doctors/{doctorId}/account")
    @PreAuthorize(SOCIETY_ADMIN)
    public DoctorAdminView linkAccount(@PathVariable Long doctorId, @RequestBody Map<String, String> body) {
        return doctorService.linkAccount(TenantSupport.requireCommunityId(), doctorId, body.get("phone"));
    }

    @PutMapping("/admin/doctors/{doctorId}/hours")
    @PreAuthorize(SOCIETY_ADMIN)
    public DoctorAdminView setHours(@PathVariable Long doctorId, @Valid @RequestBody DoctorHoursRequest request) {
        return doctorService.setHours(TenantSupport.requireCommunityId(), doctorId, request);
    }
}
