package com.carrental.server.web;

import com.carrental.core.domain.enums.InvoiceStatus;
import com.carrental.core.domain.enums.ReservationStatus;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.services.CustomerService;
import com.carrental.core.services.InvoiceService;
import com.carrental.core.services.ReservationService;
import com.carrental.core.services.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@Transactional(readOnly = true)
public class DashboardWebController {

    private final VehicleService vehicleService;
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final InvoiceService invoiceService;

    public DashboardWebController(VehicleService vehicleService,
                                   CustomerService customerService,
                                   ReservationService reservationService,
                                   InvoiceService invoiceService) {
        this.vehicleService = vehicleService;
        this.customerService = customerService;
        this.reservationService = reservationService;
        this.invoiceService = invoiceService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDate now = LocalDate.now();
        BigDecimal monthRevenue = invoiceService.getRevenueForMonth(now.getYear(), now.getMonthValue());

        model.addAttribute("totalVehicles",       vehicleService.findAll().size());
        model.addAttribute("availableVehicles",   vehicleService.countByStatus(VehicleStatus.AVAILABLE));
        model.addAttribute("activeReservations",  reservationService.countByStatus(ReservationStatus.ACTIVE));
        model.addAttribute("totalCustomers",      customerService.count());
        model.addAttribute("overdueInvoices",     invoiceService.countByStatus(InvoiceStatus.OVERDUE));
        model.addAttribute("inMaintenance",       vehicleService.countByStatus(VehicleStatus.IN_MAINTENANCE));
        model.addAttribute("monthRevenue",        monthRevenue);
        model.addAttribute("recentReservations",  reservationService.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(8).toList());

        return "dashboard";
    }
}
