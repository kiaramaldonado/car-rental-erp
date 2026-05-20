package com.carrental.presentation.controllers;

import com.carrental.core.domain.User;
import com.carrental.core.domain.enums.Permission;
import com.carrental.presentation.session.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;

@Component
public class MainController {

    @FXML private StackPane contentArea;
    @FXML private VBox sidebar;
    @FXML private Button btnDashboard;
    @FXML private Button btnFleet;
    @FXML private Button btnReservations;
    @FXML private Button btnBilling;
    @FXML private Button btnCRM;
    @FXML private Button btnMaintenance;
    @FXML private Button btnUsers;
    @FXML private Button btnLogout;
    @FXML private Label lblCurrentModule;
    @FXML private Label lblUserName;
    @FXML private Label lblUserRole;

    private final UserSession session;
    private Button activeButton;

    public MainController(UserSession session) {
        this.session = session;
    }

    @FXML
    public void initialize() {
        applyRolePermissions();
        showUserInfo();
        navigateToFirstAllowedPage();
    }

    private void showUserInfo() {
        User u = session.getCurrentUser();
        if (u != null) {
            lblUserName.setText(u.getFullName());
            lblUserRole.setText(u.getRole().getDisplayName());
        }
    }

    private void applyRolePermissions() {
        toggle(btnFleet,        Permission.VIEW_FLEET);
        toggle(btnReservations, Permission.VIEW_RESERVATIONS);
        toggle(btnBilling,      Permission.VIEW_BILLING);
        toggle(btnCRM,          Permission.VIEW_CRM);
        toggle(btnMaintenance,  Permission.VIEW_MAINTENANCE);
        toggle(btnUsers,        Permission.MANAGE_USERS);
    }

    private void toggle(Button b, Permission needed) {
        boolean visible = session.has(needed);
        b.setVisible(visible);
        b.setManaged(visible);
    }

    private void navigateToFirstAllowedPage() {
        // Dashboard is visible to anyone authenticated
        navigateTo("dashboard", btnDashboard, "Panel Principal");
    }

    @FXML private void onDashboard()    { navigateTo("dashboard",   btnDashboard,    "Panel Principal"); }
    @FXML private void onFleet()        { navigateTo("fleet",       btnFleet,        "Gestión de Flota"); }
    @FXML private void onReservations() { navigateTo("reservations",btnReservations, "Reservas y Bookings"); }
    @FXML private void onBilling()      { navigateTo("billing",     btnBilling,      "Facturación"); }
    @FXML private void onCRM()          { navigateTo("crm",         btnCRM,          "Clientes (CRM)"); }
    @FXML private void onMaintenance()  { navigateTo("maintenance", btnMaintenance,  "Mantenimiento de Vehículos"); }
    @FXML private void onUsers()        { navigateTo("users",       btnUsers,        "Gestión de Usuarios"); }

    @FXML
    private void onLogout() {
        session.clear();
        pageCacheRefreshable.clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
            loader.setControllerFactory(MainApp.springContext::getBean);
            Parent loginRoot = loader.load();
            Stage stage = (Stage) sidebar.getScene().getWindow();
            stage.getScene().setRoot(loginRoot);
            stage.setTitle("CarFleet ERP — Iniciar Sesión");
            stage.setWidth(480);
            stage.setHeight(600);
            stage.setMinWidth(420);
            stage.setMinHeight(560);
            stage.centerOnScreen();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cerrar sesión", e);
        }
    }

    /** Cached page node + a refresh callback to re-pull data when the user revisits. */
    private record CachedPage(Node node, Runnable refresh) {}
    private final Map<String, CachedPage> pageCacheRefreshable = new HashMap<>();

    private void navigateTo(String page, Button button, String title) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("sidebar-btn-active");
        }
        button.getStyleClass().add("sidebar-btn-active");
        activeButton = button;
        lblCurrentModule.setText(title);

        try {
            if (!pageCacheRefreshable.containsKey(page)) {
                FXMLLoader loader = new FXMLLoader(
                        Objects.requireNonNull(getClass().getResource("/fxml/" + page + ".fxml")));
                loader.setControllerFactory(MainApp.springContext::getBean);
                Node node = loader.load();
                Runnable refresh = refreshCallbackFor(loader.getController());
                pageCacheRefreshable.put(page, new CachedPage(node, refresh));
            }
            CachedPage cached = pageCacheRefreshable.get(page);
            contentArea.getChildren().setAll(cached.node());
            if (cached.refresh() != null) {
                // Pull fresh data from the DB every time the tab is shown
                cached.refresh().run();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load page: " + page, e);
        }
    }

    /** Returns a method-reference to each controller's data-reload method. */
    private Runnable refreshCallbackFor(Object controller) {
        if (controller instanceof DashboardController c)    return c::loadData;
        if (controller instanceof FleetController c)        return c::loadVehicles;
        if (controller instanceof ReservationsController c) return c::loadReservations;
        if (controller instanceof BillingController c)      return c::loadInvoices;
        if (controller instanceof CRMController c)          return c::loadCustomers;
        if (controller instanceof MaintenanceController c)  return c::loadRecords;
        if (controller instanceof UsersController c)        return c::loadUsers;
        return null;
    }
}
