package com.carrental.server.web;

import com.carrental.core.services.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Transactional(readOnly = true)
@RequestMapping("/customers")
public class CustomerWebController {

    private final CustomerService customerService;

    public CustomerWebController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        var list = (q == null || q.isBlank())
                ? customerService.findAll()
                : customerService.searchByKeyword(q);
        model.addAttribute("customers", list);
        model.addAttribute("q", q);
        return "customers/list";
    }
}
