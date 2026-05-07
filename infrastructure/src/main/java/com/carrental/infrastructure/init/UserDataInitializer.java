package com.carrental.infrastructure.init;

import com.carrental.core.domain.enums.UserRole;
import com.carrental.core.services.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * On first startup (empty users table), seeds one user per role so the
 * customer can log in immediately. Print credentials to the console so
 * the operator can hand them out and rotate them later.
 */
@Component
@Slf4j
public class UserDataInitializer implements CommandLineRunner {

    private final UserService userService;

    public UserDataInitializer(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (userService.count() > 0) return;

        log.info("=========================================================");
        log.info("Seeding initial users (one per role)");
        log.info("=========================================================");

        userService.createUser("admin",    "admin123",    "Administrador del Sistema", "admin@carfleet.es",   UserRole.ADMIN);
        userService.createUser("gerente",  "gerente123",  "Gerente de Sucursal",        "gerente@carfleet.es", UserRole.MANAGER);
        userService.createUser("agente",   "agente123",   "Agente de Mostrador",        "agente@carfleet.es",  UserRole.AGENT);
        userService.createUser("mecanico", "mecanico123", "Mecánico de Flota",          "taller@carfleet.es",  UserRole.MECHANIC);

        log.info("  admin    / admin123     → Administrador (acceso total)");
        log.info("  gerente  / gerente123   → Gerente (todo excepto usuarios)");
        log.info("  agente   / agente123    → Agente (reservas, CRM, ver flota/facturación)");
        log.info("  mecanico / mecanico123  → Mecánico (mantenimiento + ver flota)");
        log.info("=========================================================");
        log.info("CAMBIA ESTAS CONTRASEÑAS DESDE EL MÓDULO DE USUARIOS");
        log.info("=========================================================");
    }
}
