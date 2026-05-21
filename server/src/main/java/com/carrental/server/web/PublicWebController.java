package com.carrental.server.web;

import com.carrental.core.domain.Customer;
import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.PaymentMethod;
import com.carrental.core.domain.enums.VehicleCategory;
import com.carrental.core.services.CustomerService;
import com.carrental.core.services.InvoiceService;
import com.carrental.core.services.ReservationService;
import com.carrental.core.services.VehicleService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Front-office público: catálogo + flujo de reserva end-to-end.
 *
 * Reserva = Customer (nuevo o existente por email) + Reservation (PENDING)
 *           + Invoice (PAID si el pago simulado tiene éxito).
 * Pago: simulado — no procesa una pasarela real, solo marca la factura como
 *       pagada. Para producción aquí iría Stripe / Redsys.
 */
@Controller
@RequestMapping("/public")
public class PublicWebController {

    private static final BigDecimal IGIC_RATE = new BigDecimal("0.07");

    private final VehicleService vehicleService;
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final InvoiceService invoiceService;
    private final com.carrental.server.mail.ReservationMailService mailService;

    public PublicWebController(VehicleService vehicleService,
                                CustomerService customerService,
                                ReservationService reservationService,
                                InvoiceService invoiceService,
                                com.carrental.server.mail.ReservationMailService mailService) {
        this.vehicleService = vehicleService;
        this.customerService = customerService;
        this.reservationService = reservationService;
        this.invoiceService = invoiceService;
        this.mailService = mailService;
    }

    @GetMapping("/privacidad")
    public String privacidad() {
        return "public/privacidad";
    }

    @GetMapping({"", "/"})
    public String home(Model model) {
        model.addAttribute("featured", vehicleService.findAll().stream().limit(6).toList());
        return "public/home";
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(value = "category", required = false) VehicleCategory category,
                            @RequestParam(value = "from", required = false) String from,
                            @RequestParam(value = "to",   required = false) String to,
                            Model model) {

        List<Vehicle> vehicles;
        if (from != null && !from.isBlank() && to != null && !to.isBlank()) {
            vehicles = vehicleService.findAvailableBetween(LocalDate.parse(from), LocalDate.parse(to));
        } else {
            vehicles = vehicleService.findAll();
        }
        if (category != null) {
            vehicles = vehicles.stream().filter(v -> v.getCategory() == category).toList();
        }

        model.addAttribute("vehicles", vehicles);
        model.addAttribute("categories", VehicleCategory.values());
        model.addAttribute("category", category);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "public/catalogo";
    }

    /* ── Reservation flow ───────────────────────────────────────────────── */

    @GetMapping("/reservar/{vehicleId}")
    public String reservarForm(@PathVariable Long vehicleId,
                                @RequestParam(value = "from", required = false) String from,
                                @RequestParam(value = "to",   required = false) String to,
                                Model model) {
        Vehicle v = vehicleService.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehículo no encontrado"));

        LocalDate startDate = (from != null && !from.isBlank())
                ? LocalDate.parse(from) : LocalDate.now().plusDays(1);
        LocalDate endDate   = (to   != null && !to.isBlank())
                ? LocalDate.parse(to)   : startDate.plusDays(3);

        long days        = Math.max(1, ChronoUnit.DAYS.between(startDate, endDate));
        BigDecimal subtotal = v.getDailyRate().multiply(BigDecimal.valueOf(days));
        BigDecimal tax      = subtotal.multiply(IGIC_RATE);
        BigDecimal total    = subtotal.add(tax);

        model.addAttribute("vehicle",          v);
        model.addAttribute("from",             startDate);
        model.addAttribute("to",               endDate);
        model.addAttribute("days",             days);
        model.addAttribute("subtotal",         subtotal);
        model.addAttribute("tax",              tax);
        model.addAttribute("total",            total);
        model.addAttribute("locations",        com.carrental.core.domain.Locations.AVAILABLE);
        model.addAttribute("relocationFee",    com.carrental.core.domain.Locations.RELOCATION_FEE);
        model.addAttribute("oneWayFee",        com.carrental.core.domain.Locations.ONE_WAY_FEE);
        return "public/reservar";
    }

    @PostMapping("/reservar/confirm")
    @Transactional   // keep one Hibernate session across customer + reservation + invoice creation
    public String reservarConfirm(@RequestParam Long vehicleId,
                                    @RequestParam String from,
                                    @RequestParam String to,
                                    @RequestParam String firstName,
                                    @RequestParam String lastName,
                                    @RequestParam String email,
                                    @RequestParam String phone,
                                    @RequestParam(required = false) String address,
                                    @RequestParam(required = false) String city,
                                    @RequestParam String driverLicense,
                                    @RequestParam String licenseExpiry,
                                    @RequestParam String dateOfBirth,
                                    @RequestParam(required = false) String pickupLocation,
                                    @RequestParam(required = false) String returnLocation,
                                    @RequestParam(defaultValue = "false") boolean acceptTerms,
                                    @RequestParam(defaultValue = "false") boolean acceptPrivacy,
                                    @RequestParam String cardNumber,
                                    @RequestParam String cardExpiry,
                                    @RequestParam String cardCvc,
                                    @RequestParam String cardHolder,
                                    RedirectAttributes redirect) {

        String backUrl = "redirect:/public/reservar/" + vehicleId + "?from=" + from + "&to=" + to;

        // ── 1. Validation: collect all errors, never explode on empty/invalid input ──
        java.util.List<String> errors = new java.util.ArrayList<>();

        if (firstName == null || firstName.isBlank())  errors.add("El nombre es obligatorio.");
        if (lastName  == null || lastName.isBlank())   errors.add("Los apellidos son obligatorios.");
        if (email     == null || email.isBlank())      errors.add("El email es obligatorio.");
        else if (!email.matches("^[\\w.!#$%&'*+/=?^_`{|}~-]+@[\\w-]+(?:\\.[\\w-]+)+$"))
            errors.add("El email no tiene un formato válido.");
        if (phone     == null || phone.isBlank())      errors.add("El teléfono es obligatorio.");
        else if (!phone.matches("[+\\d\\s().-]{7,25}")) errors.add("El teléfono no es válido.");
        if (driverLicense == null || driverLicense.isBlank()) errors.add("El DNI/carnet es obligatorio.");
        if (pickupLocation == null || pickupLocation.isBlank()) errors.add("Selecciona un lugar de recogida.");
        if (returnLocation == null || returnLocation.isBlank()) errors.add("Selecciona un lugar de devolución.");

        LocalDate startDate = safeParseDate(from,          "fecha de recogida",   errors);
        LocalDate endDate   = safeParseDate(to,            "fecha de devolución", errors);
        LocalDate licExp    = safeParseDate(licenseExpiry, "caducidad del carnet", errors);
        LocalDate dob       = safeParseDate(dateOfBirth,   "fecha de nacimiento", errors);

        if (startDate != null && endDate != null) {
            if (!startDate.isBefore(endDate))      errors.add("La fecha de devolución debe ser posterior a la de recogida.");
            if (startDate.isBefore(LocalDate.now())) errors.add("La fecha de recogida no puede ser pasada.");
        }
        if (licExp != null && endDate != null && licExp.isBefore(endDate)) {
            errors.add("Tu carnet de conducir caduca antes del fin del alquiler.");
        }
        if (dob != null) {
            int age = java.time.Period.between(dob, LocalDate.now()).getYears();
            if (age < 18)  errors.add("Debes ser mayor de edad para alquilar un vehículo.");
            if (age > 120) errors.add("La fecha de nacimiento no es válida.");
        }

        // Card validation (simulated payment, but we still check format)
        String cardDigits = cardNumber == null ? "" : cardNumber.replaceAll("\\s+", "");
        if (!cardDigits.matches("\\d{13,19}"))    errors.add("El número de tarjeta no es válido (13-19 dígitos).");
        if (cardCvc == null || !cardCvc.matches("\\d{3,4}")) errors.add("El CVC no es válido (3 o 4 dígitos).");
        if (cardHolder == null || cardHolder.isBlank()) errors.add("El titular de la tarjeta es obligatorio.");
        if (cardExpiry == null || !cardExpiry.matches("\\d{2}/\\d{2}")) errors.add("La caducidad de la tarjeta debe tener formato MM/AA.");

        if (!acceptTerms)   errors.add("Debes aceptar las condiciones del alquiler.");
        if (!acceptPrivacy) errors.add("Debes aceptar la política de privacidad.");

        if (!errors.isEmpty()) {
            redirect.addFlashAttribute("errors", errors);
            return backUrl;
        }

        // ── 2. Now everything is valid — proceed ─────────────────────────────────
        Vehicle vehicle = vehicleService.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehículo no encontrado"));

        // ── Identify or create the customer ──────────────────────────────────────
        // Identity strategy:
        //   1. driver license is the strong, legally-unique identifier (DNI/carnet)
        //   2. email is the contact channel (may change over time)
        // We look up by license FIRST. If we find someone, that's the same person:
        //   their other fields get updated (e.g. new email, new phone) and we
        //   reuse the record so loyalty points accumulate and history stays unified.
        String licenseUC = driverLicense.trim().toUpperCase();
        String newEmail  = email.trim();
        final LocalDate dobFinal = dob;
        final LocalDate licExpFinal = licExp;

        Customer customer;
        Optional<Customer> byLicense = customerService.findByDriverLicense(licenseUC);

        if (byLicense.isPresent()) {
            // ─── Returning customer ─────────────────────────────────────────────
            Customer existing = byLicense.get();

            // If they're changing their email, make sure the new one isn't
            // already in use by ANOTHER customer
            if (!newEmail.equalsIgnoreCase(existing.getEmail())) {
                Optional<Customer> emailOwner = customerService.findByEmail(newEmail);
                if (emailOwner.isPresent() && !emailOwner.get().getId().equals(existing.getId())) {
                    redirect.addFlashAttribute("errors", java.util.List.of(
                            "Este email ya está vinculado a otro cliente registrado. " +
                            "Si has hecho reservas anteriormente, usa el email con el que te registraste."));
                    return backUrl;
                }
            }

            // Refresh the data — the client probably moved, changed phone, or
            // renewed their driving licence. Their first/last name is rarely
            // updated to avoid overriding a corrected canonical name.
            existing.setEmail(newEmail);
            existing.setPhone(phone.trim());
            if (address != null && !address.isBlank()) existing.setAddress(address);
            if (city    != null && !city.isBlank())    existing.setCity(city);
            existing.setLicenseExpiry(licExpFinal);
            customer = customerService.updateCustomer(existing);
        } else {
            // ─── New person (no DNI match) ──────────────────────────────────────
            // Reject if the email is already taken by someone with a different
            // DNI: that almost always means they typed the wrong DNI / are
            // trying to re-register the same person.
            if (customerService.findByEmail(newEmail).isPresent()) {
                redirect.addFlashAttribute("errors", java.util.List.of(
                        "Este email ya tiene una cuenta de cliente asociada a otro DNI/carnet. " +
                        "Revisa que has introducido correctamente tu DNI."));
                return backUrl;
            }
            customer = customerService.createCustomer(
                    Customer.builder()
                            .firstName(firstName.trim())
                            .lastName(lastName.trim())
                            .email(newEmail)
                            .phone(phone.trim())
                            .address(address)
                            .city(city)
                            .country("España")
                            .driverLicense(licenseUC)
                            .licenseExpiry(licExpFinal)
                            .dateOfBirth(dobFinal)
                            .loyaltyPoints(0)
                            .build());
        }

        Reservation reservation;
        try {
            reservation = reservationService.createReservation(
                    Reservation.builder()
                            .customer(customer)
                            .vehicle(vehicle)
                            .startDate(startDate)
                            .endDate(endDate)
                            .pickupLocation(pickupLocation)
                            .returnLocation(returnLocation)
                            .dailyRate(vehicle.getDailyRate())
                            .build());
        } catch (Exception ex) {
            redirect.addFlashAttribute("errors",
                    java.util.List.of("No se pudo crear la reserva: " + ex.getMessage()));
            return backUrl;
        }

        Invoice invoice = invoiceService.createFromReservation(reservation.getId());
        invoiceService.markAsPaid(invoice.getId(), PaymentMethod.CREDIT_CARD, LocalDate.now());
        reservationService.confirmReservation(reservation.getId());

        // 1 punto de fidelidad por cada euro gastado (truncado)
        customerService.addLoyaltyPoints(customer.getId(),
                reservation.getTotalAmount().intValue());

        // Fire-and-forget email — never breaks the booking if SMTP is down
        mailService.sendReservationConfirmation(reservation, invoice);

        return "redirect:/public/reserva/" + reservation.getReservationNumber();
    }

    /** Parse a LocalDate; on blank/invalid, collect an error and return null instead of throwing. */
    private static LocalDate safeParseDate(String value, String fieldName, java.util.List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add("La " + fieldName + " es obligatoria.");
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (java.time.format.DateTimeParseException e) {
            errors.add("La " + fieldName + " no tiene un formato válido.");
            return null;
        }
    }

    @GetMapping("/reserva/{reservationNumber}")
    @Transactional(readOnly = true)
    public String reservaConfirmada(@PathVariable String reservationNumber, Model model) {
        Reservation r = reservationService.findByReservationNumber(reservationNumber)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));
        Invoice invoice = invoiceService.findByReservationId(r.getId()).stream()
                .findFirst().orElse(null);
        model.addAttribute("reservation", r);
        model.addAttribute("invoice", invoice);
        return "public/reserva-confirmada";
    }
}
