package com.carrental.presentation.controllers;

import com.carrental.core.domain.Customer;
import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.ReservationStatus;
import com.carrental.core.services.CustomerService;
import com.carrental.core.services.ReservationService;
import com.carrental.core.services.VehicleService;
import com.carrental.presentation.util.AlertHelper;
import com.carrental.presentation.util.DialogGrid;
import com.carrental.presentation.util.CurrencyFormatter;
import com.carrental.presentation.util.DateFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
public class ReservationsController implements Initializable {

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private TableView<Reservation> tblReservations;
    @FXML private TableColumn<Reservation, String> colNumber;
    @FXML private TableColumn<Reservation, String> colCustomer;
    @FXML private TableColumn<Reservation, String> colVehicle;
    @FXML private TableColumn<Reservation, String> colStartDate;
    @FXML private TableColumn<Reservation, String> colEndDate;
    @FXML private TableColumn<Reservation, String> colDays;
    @FXML private TableColumn<Reservation, String> colStatus;
    @FXML private TableColumn<Reservation, String> colAmount;
    @FXML private Label lblCount;

    private final ReservationService reservationService;
    private final VehicleService vehicleService;
    private final CustomerService customerService;

    private ObservableList<Reservation> reservationList = FXCollections.observableArrayList();
    private FilteredList<Reservation> filteredList;

    public ReservationsController(ReservationService reservationService,
                                   VehicleService vehicleService,
                                   CustomerService customerService) {
        this.reservationService = reservationService;
        this.vehicleService = vehicleService;
        this.customerService = customerService;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupFilters();
        setupTable();
        setupSearch();
        loadReservations();
    }

    private void setupFilters() {
        cmbStatusFilter.setItems(FXCollections.observableArrayList(
                "Todos", "Pendiente", "Confirmada", "Activa", "Completada", "Cancelada", "No Presentado"));
        cmbStatusFilter.getSelectionModel().selectFirst();
        cmbStatusFilter.setOnAction(e -> applyFilters());
    }

    private void setupTable() {
        colNumber.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getReservationNumber()));
        colCustomer.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCustomer() != null ? d.getValue().getCustomer().getFullName() : ""));
        colVehicle.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getVehicle() != null ? d.getValue().getVehicle().getFullName() : ""));
        colStartDate.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getStartDate())));
        colEndDate.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getEndDate())));
        colDays.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().getTotalDays())));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().getDisplayName() : ""));
        colAmount.setCellValueFactory(d -> new SimpleStringProperty(
                CurrencyFormatter.format(d.getValue().getTotalAmount())));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                String color = switch (item) {
                    case "Pendiente"  -> "#9a6700";
                    case "Confirmada" -> "#0969da";
                    case "Activa"     -> "#1a7f37";
                    case "Completada" -> "#6e7781";
                    case "Cancelada"  -> "#cf222e";
                    default           -> "#6e7781";
                };
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });

        tblReservations.setPlaceholder(new Label("No se encontraron reservas."));
    }

    private void setupSearch() {
        filteredList = new FilteredList<>(reservationList, p -> true);
        txtSearch.textProperty().addListener((obs, o, n) -> applyFilters());
        tblReservations.setItems(filteredList);
    }

    private void applyFilters() {
        String search = txtSearch.getText().toLowerCase().trim();
        String statusFilter = cmbStatusFilter.getValue();

        filteredList.setPredicate(r -> {
            boolean matchSearch = search.isEmpty()
                    || (r.getReservationNumber() != null && r.getReservationNumber().toLowerCase().contains(search))
                    || (r.getCustomer() != null && r.getCustomer().getFullName().toLowerCase().contains(search))
                    || (r.getVehicle() != null && r.getVehicle().getFullName().toLowerCase().contains(search));
            boolean matchStatus = "Todos".equals(statusFilter)
                    || (r.getStatus() != null && r.getStatus().getDisplayName().equals(statusFilter));
            return matchSearch && matchStatus;
        });
        lblCount.setText(filteredList.size() + " reserva(s)");
    }

    @FXML
    public void loadReservations() {
        reservationList.setAll(reservationService.findAll());
        applyFilters();
    }

    @FXML
    private void onNewReservation() {
        showReservationDialog(null);
    }

    @FXML
    private void onEditReservation() {
        Reservation selected = tblReservations.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una reserva para editar."); return; }
        showReservationDialog(selected);
    }

    @FXML
    private void onConfirmReservation() {
        Reservation selected = tblReservations.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una reserva."); return; }
        try {
            reservationService.confirmReservation(selected.getId());
            loadReservations();
            AlertHelper.showInfo("Confirmada", "Reserva confirmada.");
        } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
    }

    @FXML
    private void onActivateReservation() {
        Reservation selected = tblReservations.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una reserva."); return; }
        try {
            reservationService.activateReservation(selected.getId());
            loadReservations();
            AlertHelper.showInfo("Activada", "Vehículo entregado.");
        } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
    }

    @FXML
    private void onCompleteReservation() {
        Reservation selected = tblReservations.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una reserva."); return; }
        TextInputDialog mileageDialog = new TextInputDialog(
                String.valueOf(selected.getVehicle().getMileage()));
        mileageDialog.setTitle("Completar Reserva");
        mileageDialog.setHeaderText("Introduce los km finales del " + selected.getVehicle().getLicensePlate());
        mileageDialog.setContentText("Km finales:");
        mileageDialog.showAndWait().ifPresent(mileageStr -> {
            try {
                int finalMileage = Integer.parseInt(mileageStr.trim());
                reservationService.completeReservation(selected.getId(), finalMileage);
                loadReservations();
                AlertHelper.showInfo("Completada", "Reserva completada. Vehículo devuelto.");
            } catch (NumberFormatException e) {
                AlertHelper.showError("Entrada no válida", "Introduce un número válido de kilómetros.");
            } catch (Exception e) {
                AlertHelper.showError("Error", e.getMessage());
            }
        });
    }

    @FXML
    private void onCancelReservation() {
        Reservation selected = tblReservations.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una reserva."); return; }
        if (AlertHelper.showConfirm("Cancelar Reserva",
                "¿Cancelar la reserva " + selected.getReservationNumber() + "?")) {
            try {
                reservationService.cancelReservation(selected.getId());
                loadReservations();
            } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
        }
    }

    private void showReservationDialog(Reservation reservation) {
        boolean isNew = reservation == null;
        Dialog<Reservation> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Nueva Reserva" : "Editar Reserva");
        dialog.setHeaderText(isNew ? "Crear una nueva reserva" : "Editar reserva " + reservation.getReservationNumber());

        ButtonType saveBtn = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = DialogGrid.create();
        grid.setPadding(new Insets(20, 20, 10, 20));

        List<Customer> customers = customerService.findAll();
        List<Vehicle> vehicles = vehicleService.findAll();

        ComboBox<Customer> cmbCustomer = new ComboBox<>(FXCollections.observableArrayList(customers));
        ComboBox<Vehicle> cmbVehicle = new ComboBox<>(FXCollections.observableArrayList(vehicles));
        DatePicker dpStart = new DatePicker(isNew ? LocalDate.now() : reservation.getStartDate());
        DatePicker dpEnd   = new DatePicker(isNew ? LocalDate.now().plusDays(3) : reservation.getEndDate());
        ComboBox<String> cmbPickup = new ComboBox<>(FXCollections.observableArrayList(
                com.carrental.core.domain.Locations.AVAILABLE));
        cmbPickup.setPromptText("Selecciona…");
        cmbPickup.setMaxWidth(Double.MAX_VALUE);
        if (reservation != null && reservation.getPickupLocation() != null)
            cmbPickup.setValue(reservation.getPickupLocation());

        ComboBox<String> cmbReturn = new ComboBox<>(FXCollections.observableArrayList(
                com.carrental.core.domain.Locations.AVAILABLE));
        cmbReturn.setPromptText("Selecciona…");
        cmbReturn.setMaxWidth(Double.MAX_VALUE);
        if (reservation != null && reservation.getReturnLocation() != null)
            cmbReturn.setValue(reservation.getReturnLocation());

        // Default return location = pickup location (most common case)
        cmbPickup.valueProperty().addListener((obs, oldV, newV) -> {
            if (cmbReturn.getValue() == null && newV != null) cmbReturn.setValue(newV);
        });
        TextField txtDiscount = new TextField(reservation != null && reservation.getDiscountAmount() != null ? reservation.getDiscountAmount().toPlainString() : "0");
        TextField txtExtra   = new TextField(reservation != null && reservation.getExtraCharges() != null ? reservation.getExtraCharges().toPlainString() : "0");
        TextArea  txtNotes   = new TextArea(reservation != null && reservation.getNotes() != null ? reservation.getNotes() : "");
        txtNotes.setPrefRowCount(2);

        cmbCustomer.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Customer c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null : c.getFullName() + " (" + c.getEmail() + ")");
            }
        });
        cmbCustomer.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Customer c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null : c.getFullName());
            }
        });

        cmbVehicle.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Vehicle v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v.getLicensePlate() + " — " + v.getFullName() + " (" + CurrencyFormatter.format(v.getDailyRate()) + "/day)");
            }
        });
        cmbVehicle.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Vehicle v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v.getLicensePlate() + " — " + v.getFullName());
            }
        });

        if (!isNew) {
            customers.stream().filter(c -> c.getId().equals(reservation.getCustomer().getId())).findFirst().ifPresent(cmbCustomer::setValue);
            vehicles.stream().filter(v -> v.getId().equals(reservation.getVehicle().getId())).findFirst().ifPresent(cmbVehicle::setValue);
        }

        int row = 0;
        grid.add(new Label("Cliente:"),        0, row); grid.add(cmbCustomer, 1, row++);
        grid.add(new Label("Vehículo:"),         0, row); grid.add(cmbVehicle,  1, row++);
        grid.add(new Label("Fecha Inicio:"),      0, row); grid.add(dpStart,     1, row++);
        grid.add(new Label("Fecha Fin:"),        0, row); grid.add(dpEnd,       1, row++);
        grid.add(new Label("Lugar Recogida:"), 0, row); grid.add(cmbPickup,   1, row++);
        grid.add(new Label("Lugar Devolución:"), 0, row); grid.add(cmbReturn,   1, row++);
        grid.add(new Label("Cargos extra (€):"),0, row); grid.add(txtExtra,   1, row++);
        grid.add(new Label("Descuento (€):"),    0, row); grid.add(txtDiscount, 1, row++);
        grid.add(new Label("Notas:"),           0, row); grid.add(txtNotes,    1, row);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(520);

        com.carrental.presentation.util.SaveButtonGuard.install(dialog, saveBtn, () -> {
            java.util.List<String> errs = new java.util.ArrayList<>();
            if (cmbCustomer.getValue() == null) errs.add("Selecciona un cliente.");
            if (cmbVehicle.getValue() == null)  errs.add("Selecciona un vehículo.");
            if (dpStart.getValue() == null)     errs.add("Falta la fecha de inicio.");
            if (dpEnd.getValue() == null)       errs.add("Falta la fecha de fin.");
            if (dpStart.getValue() != null && dpEnd.getValue() != null) {
                if (!dpStart.getValue().isBefore(dpEnd.getValue()))
                    errs.add("La fecha de fin debe ser posterior a la de inicio.");
            }
            // Numeric fields if user typed something
            if (!txtExtra.getText().trim().isEmpty()) {
                try { new BigDecimal(txtExtra.getText().trim().replace(",", ".")); }
                catch (Exception e) { errs.add("Cargos extra: introduce un número válido."); }
            }
            if (!txtDiscount.getText().trim().isEmpty()) {
                try { new BigDecimal(txtDiscount.getText().trim().replace(",", ".")); }
                catch (Exception e) { errs.add("Descuento: introduce un número válido."); }
            }
            return errs;
        });

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                Reservation r = isNew ? new Reservation() : reservation;
                r.setCustomer(cmbCustomer.getValue());
                r.setVehicle(cmbVehicle.getValue());
                r.setStartDate(dpStart.getValue());
                r.setEndDate(dpEnd.getValue());
                r.setPickupLocation(cmbPickup.getValue());
                r.setReturnLocation(cmbReturn.getValue());
                try { r.setExtraCharges(new BigDecimal(txtExtra.getText().trim())); } catch (Exception e) { r.setExtraCharges(BigDecimal.ZERO); }
                try { r.setDiscountAmount(new BigDecimal(txtDiscount.getText().trim())); } catch (Exception e) { r.setDiscountAmount(BigDecimal.ZERO); }
                r.setNotes(txtNotes.getText().trim());
                if (r.getVehicle() != null) r.setDailyRate(r.getVehicle().getDailyRate());
                r.setTotalAmount(r.calculateTotalAmount());
                return r;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(r -> {
            try {
                if (isNew) reservationService.createReservation(r);
                else       reservationService.updateReservation(r);
                loadReservations();
                AlertHelper.showInfo("Guardado", "Reserva guardada correctamente.");
            } catch (Exception e) { AlertHelper.showError("Error al guardar", e.getMessage()); }
        });
    }
}
