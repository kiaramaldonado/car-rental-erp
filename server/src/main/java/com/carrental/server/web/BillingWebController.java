package com.carrental.server.web;

import com.carrental.core.domain.enums.InvoiceStatus;
import com.carrental.core.services.InvoiceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@Transactional(readOnly = true)
@RequestMapping("/billing")
public class BillingWebController {

    private final InvoiceService invoiceService;

    public BillingWebController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public String list(@RequestParam(value = "status", required = false) InvoiceStatus status,
                        Model model) {
        var list = invoiceService.findAll().stream()
                .filter(i -> status == null || i.getStatus() == status)
                .toList();
        model.addAttribute("invoices", list);
        model.addAttribute("statuses", InvoiceStatus.values());
        model.addAttribute("statusFilter", status);
        model.addAttribute("totalRevenue", invoiceService.getTotalRevenue());
        model.addAttribute("paidCount", invoiceService.countByStatus(InvoiceStatus.PAID));
        model.addAttribute("overdueCount", invoiceService.countByStatus(InvoiceStatus.OVERDUE));
        return "billing/list";
    }

    @Transactional
    @PostMapping("/{id}/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String send(@PathVariable Long id) {
        invoiceService.sendInvoice(id);
        return "redirect:/billing";
    }

    @Transactional
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String cancel(@PathVariable Long id) {
        invoiceService.cancelInvoice(id);
        return "redirect:/billing";
    }
}
