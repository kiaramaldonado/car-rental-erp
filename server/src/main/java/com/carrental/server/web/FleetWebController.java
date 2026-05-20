package com.carrental.server.web;

import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.FuelType;
import com.carrental.core.domain.enums.TransmissionType;
import com.carrental.core.domain.enums.VehicleCategory;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.services.VehicleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@Transactional(readOnly = true)
@RequestMapping("/fleet")
public class FleetWebController {

    private final VehicleService vehicleService;

    public FleetWebController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q,
                       @RequestParam(value = "status", required = false) VehicleStatus status,
                       Model model) {
        var vehicles = vehicleService.findAll().stream()
                .filter(v -> q == null || q.isBlank()
                        || v.getLicensePlate().toLowerCase().contains(q.toLowerCase())
                        || v.getMake().toLowerCase().contains(q.toLowerCase())
                        || v.getModel().toLowerCase().contains(q.toLowerCase()))
                .filter(v -> status == null || v.getStatus() == status)
                .toList();

        model.addAttribute("vehicles", vehicles);
        model.addAttribute("statuses", VehicleStatus.values());
        model.addAttribute("q", q);
        model.addAttribute("statusFilter", status);
        return "fleet/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String newForm(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        addFormCatalogues(model);
        return "fleet/form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String editForm(@PathVariable Long id, Model model) {
        Vehicle v = vehicleService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehículo no encontrado"));
        model.addAttribute("vehicle", v);
        addFormCatalogues(model);
        return "fleet/form";
    }

    @Transactional
    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String save(@ModelAttribute Vehicle vehicle) {
        if (vehicle.getId() == null) {
            vehicleService.createVehicle(vehicle);
        } else {
            vehicleService.updateVehicle(vehicle);
        }
        return "redirect:/fleet";
    }

    @Transactional
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String delete(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return "redirect:/fleet";
    }

    private void addFormCatalogues(Model model) {
        model.addAttribute("categories",   VehicleCategory.values());
        model.addAttribute("fuelTypes",    FuelType.values());
        model.addAttribute("transmissions",TransmissionType.values());
        model.addAttribute("statuses",     VehicleStatus.values());
    }
}
