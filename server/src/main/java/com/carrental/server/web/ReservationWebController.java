package com.carrental.server.web;

import com.carrental.core.domain.enums.ReservationStatus;
import com.carrental.core.services.ReservationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@Transactional(readOnly = true)
@RequestMapping("/reservations")
public class ReservationWebController {

    private final ReservationService reservationService;

    public ReservationWebController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public String list(@RequestParam(value = "status", required = false) ReservationStatus status,
                       Model model) {
        var list = reservationService.findAll().stream()
                .filter(r -> status == null || r.getStatus() == status)
                .toList();
        model.addAttribute("reservations", list);
        model.addAttribute("statuses", ReservationStatus.values());
        model.addAttribute("statusFilter", status);
        return "reservations/list";
    }

    @Transactional
    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public String confirm(@PathVariable Long id) {
        reservationService.confirmReservation(id);
        return "redirect:/reservations";
    }

    @Transactional
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public String cancel(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return "redirect:/reservations";
    }
}
