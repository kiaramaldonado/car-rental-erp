package com.carrental.server.web;

import com.carrental.core.services.MaintenanceService;
import com.carrental.core.services.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Transactional(readOnly = true)
@RequestMapping("/maintenance")
public class MaintenanceWebController {

    private final MaintenanceService maintenanceService;
    private final VehicleService vehicleService;

    public MaintenanceWebController(MaintenanceService maintenanceService, VehicleService vehicleService) {
        this.maintenanceService = maintenanceService;
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public String list(@RequestParam(value = "vehicleId", required = false) Long vehicleId, Model model) {
        var records = vehicleId == null
                ? maintenanceService.findAll()
                : maintenanceService.findByVehicleId(vehicleId);

        model.addAttribute("records", records);
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("vehicleFilter", vehicleId);
        return "maintenance/list";
    }
}
