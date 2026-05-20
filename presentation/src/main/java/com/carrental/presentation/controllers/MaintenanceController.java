package com.carrental.presentation.controllers;

import com.carrental.core.domain.MaintenanceRecord;
import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.MaintenanceType;
import com.carrental.core.services.MaintenanceService;
import com.carrental.core.services.VehicleService;
import com.carrental.presentation.util.AlertHelper;
import com.carrental.presentation.util.DialogGrid;
import com.carrental.presentation.util.CurrencyFormatter;
import com.carrental.presentation.util.DateFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.ResourceBundle;

@Component
public class MaintenanceController implements Initializable {

    @FXML private ComboBox<Vehicle> cmbVehicleFilter;
    @FXML private TableView<MaintenanceRecord> tblMaintenance;
    @FXML private TableColumn<MaintenanceRecord, String> colVehicle;
    @FXML private TableColumn<MaintenanceRecord, String> colDate;
    @FXML private TableColumn<MaintenanceRecord, String> colType;
    @FXML private TableColumn<MaintenanceRecord, String> colDescription;
    @FXML private TableColumn<MaintenanceRecord, String> colCost;
    @FXML private TableColumn<MaintenanceRecord, String> colMileage;
    @FXML private TableColumn<MaintenanceRecord, String> colTechnician;
    @FXML private TableColumn<MaintenanceRecord, String> colCompleted;
    @FXML private Label lblTotalCost;

    private final MaintenanceService maintenanceService;
    private final VehicleService vehicleService;

    private ObservableList<MaintenanceRecord> records = FXCollections.observableArrayList();

    public MaintenanceController(MaintenanceService maintenanceService, VehicleService vehicleService) {
        this.maintenanceService = maintenanceService;
        this.vehicleService = vehicleService;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupVehicleFilter();
        setupTable();
        loadRecords();
    }

    private void setupVehicleFilter() {
        List<Vehicle> vehicles = vehicleService.findAll();
        Vehicle allVehicles = new Vehicle();
        allVehicles.setMake("All");
        allVehicles.setModel("Vehicles");

        ObservableList<Vehicle> items = FXCollections.observableArrayList();
        items.add(allVehicles);
        items.addAll(vehicles);
        cmbVehicleFilter.setItems(items);

        cmbVehicleFilter.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Vehicle v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v.getId() == null ? "Todos los Vehículos" : v.getLicensePlate() + " — " + v.getFullName());
            }
        });
        cmbVehicleFilter.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Vehicle v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v.getId() == null ? "Todos los Vehículos" : v.getLicensePlate() + " — " + v.getFullName());
            }
        });

        cmbVehicleFilter.getSelectionModel().selectFirst();
        cmbVehicleFilter.setOnAction(e -> applyFilter());
    }

    private void setupTable() {
        colVehicle.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getVehicle() != null ? d.getValue().getVehicle().getLicensePlate() + " " + d.getValue().getVehicle().getModel() : ""));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getServiceDate())));
        colType.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMaintenanceType() != null ? d.getValue().getMaintenanceType().getDisplayName() : ""));
        colDescription.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));
        colCost.setCellValueFactory(d -> new SimpleStringProperty(CurrencyFormatter.format(d.getValue().getCost())));
        colMileage.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("%,d km", d.getValue().getMileageAtService())));
        colTechnician.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getTechnicianName() != null ? d.getValue().getTechnicianName() : "—"));
        colCompleted.setCellValueFactory(d -> new SimpleStringProperty(
                Boolean.TRUE.equals(d.getValue().getCompleted()) ? "✓ Realizado" : "○ Pendiente"));

        tblMaintenance.setPlaceholder(new Label("No se encontraron registros."));
        tblMaintenance.setItems(records);
    }

    private void applyFilter() {
        Vehicle selected = cmbVehicleFilter.getValue();
        if (selected == null || selected.getId() == null) {
            records.setAll(maintenanceService.findAll());
        } else {
            records.setAll(maintenanceService.findByVehicleId(selected.getId()));
        }
        BigDecimal total = records.stream()
                .map(MaintenanceRecord::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblTotalCost.setText("Total mostrado: " + CurrencyFormatter.format(total));
    }

    @FXML
    public void loadRecords() {
        applyFilter();
    }

    @FXML
    private void onAddRecord() {
        showRecordDialog(null);
    }

    @FXML
    private void onEditRecord() {
        MaintenanceRecord selected = tblMaintenance.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona un registro para editar."); return; }
        showRecordDialog(selected);
    }

    @FXML
    private void onDeleteRecord() {
        MaintenanceRecord selected = tblMaintenance.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona un registro para eliminar."); return; }
        if (AlertHelper.showConfirm("Eliminar Registro", "¿Eliminar este registro?")) {
            try {
                maintenanceService.deleteRecord(selected.getId());
                loadRecords();
            } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
        }
    }

    private void showRecordDialog(MaintenanceRecord record) {
        boolean isNew = record == null;
        Dialog<MaintenanceRecord> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Añadir Registro de Mantenimiento" : "Editar Registro de Mantenimiento");
        ButtonType saveBtn = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = DialogGrid.create();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        List<Vehicle> vehicles = vehicleService.findAll();
        ComboBox<Vehicle> cmbVehicle = new ComboBox<>(FXCollections.observableArrayList(vehicles));
        cmbVehicle.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Vehicle v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v.getLicensePlate() + " — " + v.getFullName());
            }
        });
        cmbVehicle.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Vehicle v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : v.getLicensePlate() + " — " + v.getFullName());
            }
        });

        ComboBox<MaintenanceType> cmbType = new ComboBox<>(FXCollections.observableArrayList(MaintenanceType.values()));
        DatePicker dpDate = new DatePicker(isNew ? LocalDate.now() : record.getServiceDate());
        TextField txtDescription = new TextField(isNew ? "" : record.getDescription());
        TextField txtCost        = new TextField(isNew ? "" : record.getCost().toPlainString());
        TextField txtMileage     = new TextField(isNew ? "" : String.valueOf(record.getMileageAtService()));
        // Auto-fill mileage with the selected vehicle's current km (editable).
        // Only fills when adding a new record, or when the user changes vehicle.
        cmbVehicle.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && (isNew || (oldV != null && !oldV.getId().equals(newV.getId())))) {
                txtMileage.setText(String.valueOf(newV.getMileage()));
            }
        });
        TextField txtNextMileage = new TextField(isNew || record.getNextServiceMileage() == null ? "" : String.valueOf(record.getNextServiceMileage()));
        DatePicker dpNextDate    = new DatePicker(isNew || record.getNextServiceDate() == null ? LocalDate.now().plusMonths(6) : record.getNextServiceDate());
        TextField txtTechnician  = new TextField(isNew || record.getTechnicianName() == null ? "" : record.getTechnicianName());
        TextField txtWorkshop    = new TextField(isNew || record.getWorkshopName() == null ? "" : record.getWorkshopName());
        CheckBox  chkCompleted   = new CheckBox("Completada");
        chkCompleted.setSelected(isNew || Boolean.TRUE.equals(record.getCompleted()));

        if (!isNew) {
            vehicles.stream().filter(v -> v.getId().equals(record.getVehicle().getId())).findFirst().ifPresent(cmbVehicle::setValue);
            cmbType.setValue(record.getMaintenanceType());
        } else {
            cmbVehicle.getSelectionModel().selectFirst();
            cmbType.getSelectionModel().selectFirst();
        }

        int row = 0;
        grid.add(new Label("Vehículo:"),          0, row); grid.add(cmbVehicle,    1, row++);
        grid.add(new Label("Tipo:"),             0, row); grid.add(cmbType,       1, row++);
        grid.add(new Label("Fecha de Servicio:"),     0, row); grid.add(dpDate,        1, row++);
        grid.add(new Label("Descripción:"),      0, row); grid.add(txtDescription,1, row++);
        grid.add(new Label("Coste (€):"),         0, row); grid.add(txtCost,       1, row++);
        grid.add(new Label("Kilómetros:"),          0, row); grid.add(txtMileage,    1, row++);
        grid.add(new Label("Próximo Servicio (km):"), 0, row); grid.add(txtNextMileage,1, row++);
        grid.add(new Label("Próximo Servicio (fecha):"),    0, row); grid.add(dpNextDate,    1, row++);
        grid.add(new Label("Técnico:"),       0, row); grid.add(txtTechnician, 1, row++);
        grid.add(new Label("Taller:"),         0, row); grid.add(txtWorkshop,   1, row++);
        grid.add(new Label(""),                  0, row); grid.add(chkCompleted,  1, row);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(480);

        com.carrental.presentation.util.SaveButtonGuard.install(dialog, saveBtn, () -> {
            java.util.List<String> errs = new java.util.ArrayList<>();
            if (cmbVehicle.getValue() == null) errs.add("Selecciona un vehículo.");
            if (cmbType.getValue() == null)    errs.add("Selecciona un tipo de mantenimiento.");
            if (dpDate.getValue() == null)     errs.add("Falta la fecha del servicio.");
            if (txtDescription.getText().trim().isEmpty())
                errs.add("La descripción es obligatoria.");
            try {
                BigDecimal c = new BigDecimal(txtCost.getText().trim().replace(",", "."));
                if (c.signum() < 0) errs.add("El coste no puede ser negativo.");
            } catch (Exception e) { errs.add("El coste debe ser un número (ej. 95.00)."); }
            try {
                int km = Integer.parseInt(txtMileage.getText().trim());
                if (km < 0) errs.add("Los kilómetros no pueden ser negativos.");
            } catch (Exception e) { errs.add("Los kilómetros deben ser un número."); }
            return errs;
        });

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                MaintenanceRecord r = isNew ? new MaintenanceRecord() : record;
                r.setVehicle(cmbVehicle.getValue());
                r.setMaintenanceType(cmbType.getValue());
                r.setServiceDate(dpDate.getValue());
                r.setDescription(txtDescription.getText().trim());
                try { r.setCost(new BigDecimal(txtCost.getText().trim())); } catch (Exception e) { r.setCost(BigDecimal.ZERO); }
                try { r.setMileageAtService(Integer.parseInt(txtMileage.getText().trim())); } catch (Exception e) { r.setMileageAtService(0); }
                try { r.setNextServiceMileage(Integer.parseInt(txtNextMileage.getText().trim())); } catch (Exception e) { r.setNextServiceMileage(null); }
                r.setNextServiceDate(dpNextDate.getValue());
                r.setTechnicianName(txtTechnician.getText().trim());
                r.setWorkshopName(txtWorkshop.getText().trim());
                r.setCompleted(chkCompleted.isSelected());
                return r;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(r -> {
            try {
                if (isNew) maintenanceService.scheduleService(r);
                else       maintenanceService.updateRecord(r);
                loadRecords();
                AlertHelper.showInfo("Guardado", "Registro de mantenimiento guardado.");
            } catch (Exception e) { AlertHelper.showError("Error al guardar", e.getMessage()); }
        });
    }
}
