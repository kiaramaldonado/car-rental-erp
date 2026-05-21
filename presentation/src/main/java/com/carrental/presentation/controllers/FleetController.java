package com.carrental.presentation.controllers;

import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.FuelType;
import com.carrental.core.domain.enums.TransmissionType;
import com.carrental.core.domain.enums.VehicleCategory;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.domain.enums.Permission;
import com.carrental.core.services.VehicleService;
import com.carrental.presentation.session.UserSession;
import com.carrental.presentation.util.AlertHelper;
import com.carrental.presentation.util.DialogGrid;
import com.carrental.presentation.util.CurrencyFormatter;
import com.carrental.presentation.util.FormValidator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import com.carrental.core.domain.Locations;
import org.kordamp.ikonli.javafx.FontIcon;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
public class FleetController implements Initializable {

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private ComboBox<String> cmbCategoryFilter;
    @FXML private TableView<Vehicle> tblVehicles;
    @FXML private TableColumn<Vehicle, String> colImage;
    @FXML private TableColumn<Vehicle, String> colPlate;
    @FXML private TableColumn<Vehicle, String> colMakeModel;
    @FXML private TableColumn<Vehicle, String> colYear;
    @FXML private TableColumn<Vehicle, String> colCategory;
    @FXML private TableColumn<Vehicle, String> colFuel;
    @FXML private TableColumn<Vehicle, String> colStatus;
    @FXML private TableColumn<Vehicle, String> colRate;
    @FXML private TableColumn<Vehicle, String> colMileage;
    @FXML private TableColumn<Vehicle, String> colLocation;
    @FXML private Label lblCount;
    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;

    private final VehicleService vehicleService;
    private final UserSession session;
    private final ObservableList<Vehicle> vehicleList = FXCollections.observableArrayList();
    private FilteredList<Vehicle> filteredList;

    public FleetController(VehicleService vehicleService, UserSession session) {
        this.vehicleService = vehicleService;
        this.session = session;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupFilters();
        setupTable();
        setupSearch();
        applyPermissions();
        loadVehicles();
    }

    private void applyPermissions() {
        boolean canManage = session.has(Permission.MANAGE_FLEET);
        btnAdd.setDisable(!canManage);
        btnEdit.setDisable(!canManage);
        btnDelete.setDisable(!canManage);
    }

    private void setupFilters() {
        cmbStatusFilter.setItems(FXCollections.observableArrayList(
                "Todos", "Disponible", "Alquilado", "Reservado", "En Mantenimiento", "Fuera de Servicio"));
        cmbStatusFilter.getSelectionModel().selectFirst();
        cmbCategoryFilter.setItems(FXCollections.observableArrayList(
                "Todas", "Económico", "Compacto", "Mediano", "Grande",
                "SUV", "Lujo", "Furgoneta", "Pickup", "Eléctrico", "Descapotable"));
        cmbCategoryFilter.getSelectionModel().selectFirst();
        cmbStatusFilter.setOnAction(e -> applyFilters());
        cmbCategoryFilter.setOnAction(e -> applyFilters());
    }

    private void setupTable() {
        // Image column with placeholder when no URL
        colImage.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getImageUrl() != null ? d.getValue().getImageUrl() : ""));
        colImage.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String url, boolean empty) {
                super.updateItem(url, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                StackPane container = new StackPane();
                container.setPrefSize(56, 38);
                container.setAlignment(Pos.CENTER);
                if (url != null && !url.isBlank()) {
                    try {
                        ImageView iv = new ImageView(new Image(url, 56, 38, true, true, true));
                        iv.setPreserveRatio(true);
                        iv.setFitHeight(38);
                        container.getChildren().add(iv);
                    } catch (Exception e) {
                        container.getChildren().add(makePlaceholderIcon());
                    }
                } else {
                    container.getChildren().add(makePlaceholderIcon());
                }
                setGraphic(container);
                setText(null);
            }

            private FontIcon makePlaceholderIcon() {
                FontIcon icon = new FontIcon("fas-car");
                icon.setIconSize(22);
                icon.setIconColor(Color.web("#8c959f"));
                return icon;
            }
        });

        colPlate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLicensePlate()));
        colMakeModel.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMake() + " " + d.getValue().getModel()));
        colYear.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().getYear())));
        colCategory.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCategory() != null ? d.getValue().getCategory().getDisplayName() : ""));
        colFuel.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFuelType() != null ? d.getValue().getFuelType().getDisplayName() : ""));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().getDisplayName() : ""));
        colRate.setCellValueFactory(d -> new SimpleStringProperty(
                CurrencyFormatter.format(d.getValue().getDailyRate())));
        colMileage.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("%,d km", d.getValue().getMileage())));
        colLocation.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCurrentLocation() != null ? d.getValue().getCurrentLocation() : "—"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                String color = switch (item) {
                    case "Disponible"      -> "#1a7f37";
                    case "Alquilado"       -> "#0969da";
                    case "Reservado"       -> "#9a6700";
                    case "En Mantenimiento"-> "#cf222e";
                    default                -> "#6e7781";
                };
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });

        tblVehicles.setPlaceholder(new Label("No se encontraron vehículos."));
        tblVehicles.setRowFactory(tv -> {
            TableRow<Vehicle> row = new TableRow<>();
            row.setPrefHeight(48);
            return row;
        });
    }

    private void setupSearch() {
        filteredList = new FilteredList<>(vehicleList, p -> true);
        txtSearch.textProperty().addListener((obs, o, n) -> applyFilters());
        tblVehicles.setItems(filteredList);
    }

    private void applyFilters() {
        String search = txtSearch.getText().toLowerCase().trim();
        String statusFilter = cmbStatusFilter.getValue();
        String categoryFilter = cmbCategoryFilter.getValue();

        filteredList.setPredicate(v -> {
            boolean matchSearch = search.isEmpty()
                    || v.getLicensePlate().toLowerCase().contains(search)
                    || v.getMake().toLowerCase().contains(search)
                    || v.getModel().toLowerCase().contains(search)
                    || (v.getColor() != null && v.getColor().toLowerCase().contains(search));
            boolean matchStatus = "Todos".equals(statusFilter)
                    || (v.getStatus() != null && v.getStatus().getDisplayName().equals(statusFilter));
            boolean matchCategory = "Todas".equals(categoryFilter)
                    || (v.getCategory() != null && v.getCategory().getDisplayName().equals(categoryFilter));
            return matchSearch && matchStatus && matchCategory;
        });

        lblCount.setText(filteredList.size() + " vehículo(s)");
    }

    @FXML
    public void loadVehicles() {
        vehicleList.setAll(vehicleService.findAll());
        applyFilters();
    }

    @FXML
    private void onAddVehicle() {
        showVehicleDialog(null);
    }

    @FXML
    private void onEditVehicle() {
        Vehicle selected = tblVehicles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showInfo("Sin selección", "Selecciona un vehículo para editar.");
            return;
        }
        showVehicleDialog(selected);
    }

    @FXML
    private void onDeleteVehicle() {
        Vehicle selected = tblVehicles.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showInfo("Sin selección", "Selecciona un vehículo para eliminar.");
            return;
        }
        if (AlertHelper.showConfirm("Confirmar eliminación",
                "¿Eliminar el vehículo " + selected.getLicensePlate() + "? Esta acción no se puede deshacer.")) {
            try {
                vehicleService.deleteVehicle(selected.getId());
                loadVehicles();
                AlertHelper.showInfo("Eliminado", "Vehículo eliminado correctamente.");
            } catch (Exception e) {
                AlertHelper.showError("Error al eliminar", e.getMessage());
            }
        }
    }

    private void showVehicleDialog(Vehicle vehicle) {
        boolean isNew = vehicle == null;
        Dialog<Vehicle> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Añadir Vehículo" : "Editar Vehículo");
        dialog.setHeaderText(isNew ? "Introduce los datos del vehículo" : "Editar: " + vehicle.getLicensePlate());

        ButtonType saveBtn = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE));

        GridPane grid = DialogGrid.create();
        grid.setPadding(new Insets(20, 20, 10, 20));

        TextField txtMake     = new TextField(vehicle != null ? vehicle.getMake() : "");
        TextField txtModel    = new TextField(vehicle != null ? vehicle.getModel() : "");
        TextField txtYear     = new TextField(vehicle != null ? String.valueOf(vehicle.getYear()) : "");
        TextField txtPlate    = new TextField(vehicle != null ? vehicle.getLicensePlate() : "");
        TextField txtColor    = new TextField(vehicle != null ? vehicle.getColor() : "");
        TextField txtRate     = new TextField(vehicle != null ? vehicle.getDailyRate().toPlainString() : "");
        TextField txtMileage  = new TextField(vehicle != null ? String.valueOf(vehicle.getMileage()) : "0");
        TextField txtSeats    = new TextField(vehicle != null ? String.valueOf(vehicle.getSeats()) : "5");
        TextField txtImageUrl = new TextField(vehicle != null && vehicle.getImageUrl() != null ? vehicle.getImageUrl() : "");
        txtImageUrl.setPromptText("URL de imagen (opcional)");
        TextField txtNotes    = new TextField(vehicle != null && vehicle.getNotes() != null ? vehicle.getNotes() : "");

        ComboBox<VehicleCategory> cmbCategory = new ComboBox<>(
                FXCollections.observableArrayList(VehicleCategory.values()));
        ComboBox<FuelType> cmbFuel = new ComboBox<>(
                FXCollections.observableArrayList(FuelType.values()));
        ComboBox<TransmissionType> cmbTransmission = new ComboBox<>(
                FXCollections.observableArrayList(TransmissionType.values()));
        ComboBox<VehicleStatus> cmbStatus = new ComboBox<>(
                FXCollections.observableArrayList(VehicleStatus.values()));
        // Location select: use canonical list from core.domain.Locations and allow custom entries
        ComboBox<String> cmbLocation = new ComboBox<>(FXCollections.observableArrayList(Locations.AVAILABLE));
        cmbLocation.setEditable(true);

        if (vehicle != null) {
            cmbCategory.setValue(vehicle.getCategory());
            cmbFuel.setValue(vehicle.getFuelType());
            cmbTransmission.setValue(vehicle.getTransmission());
            cmbStatus.setValue(vehicle.getStatus());
            cmbLocation.setValue(vehicle.getCurrentLocation());
        } else {
            cmbCategory.getSelectionModel().selectFirst();
            cmbFuel.getSelectionModel().selectFirst();
            cmbTransmission.getSelectionModel().selectFirst();
            cmbStatus.setValue(VehicleStatus.AVAILABLE);
            if (!cmbLocation.getItems().isEmpty()) cmbLocation.getSelectionModel().selectFirst();
        }

        int row = 0;
        grid.add(new Label("Marca:"),         0, row); grid.add(txtMake,         1, row++);
        grid.add(new Label("Modelo:"),        0, row); grid.add(txtModel,        1, row++);
        grid.add(new Label("Año:"),           0, row); grid.add(txtYear,         1, row++);
        grid.add(new Label("Matrícula:"),     0, row); grid.add(txtPlate,        1, row++);
        grid.add(new Label("Color:"),         0, row); grid.add(txtColor,        1, row++);
        grid.add(new Label("Categoría:"),     0, row); grid.add(cmbCategory,     1, row++);
        grid.add(new Label("Combustible:"),   0, row); grid.add(cmbFuel,         1, row++);
        grid.add(new Label("Transmisión:"),   0, row); grid.add(cmbTransmission, 1, row++);
        grid.add(new Label("Plazas:"),        0, row); grid.add(txtSeats,        1, row++);
        grid.add(new Label("Tarifa/día (€):"),0, row); grid.add(txtRate,         1, row++);
        grid.add(new Label("Kilómetros:"),    0, row); grid.add(txtMileage,      1, row++);
        grid.add(new Label("Estado:"),        0, row); grid.add(cmbStatus,       1, row++);
        grid.add(new Label("Ubicación:"),     0, row); grid.add(cmbLocation,     1, row++);
        grid.add(new Label("URL Imagen:"),    0, row); grid.add(txtImageUrl,     1, row++);
        grid.add(new Label("Notas:"),         0, row); grid.add(txtNotes,        1, row);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(520);

        // ── Intercept the Save button to validate before the dialog closes ──
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveBtn);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            java.util.List<String> errs = new java.util.ArrayList<>();
            if (txtMake.getText().trim().isEmpty())  errs.add("La marca es obligatoria.");
            if (txtModel.getText().trim().isEmpty()) errs.add("El modelo es obligatorio.");
            try {
                int y = Integer.parseInt(txtYear.getText().trim());
                if (y < 1980 || y > 2030) errs.add("El año debe estar entre 1980 y 2030.");
            } catch (Exception e) { errs.add("El año debe ser un número."); }
            if (txtPlate.getText().trim().length() < 4) errs.add("La matrícula debe tener al menos 4 caracteres.");
            try {
                int s = Integer.parseInt(txtSeats.getText().trim());
                if (s < 1 || s > 50) errs.add("Las plazas deben estar entre 1 y 50.");
            } catch (Exception e) { errs.add("Las plazas deben ser un número."); }
            try {
                java.math.BigDecimal r = new java.math.BigDecimal(txtRate.getText().trim().replace(",", "."));
                if (r.signum() < 0 || r.compareTo(new java.math.BigDecimal("9999")) > 0)
                    errs.add("La tarifa debe estar entre 0 y 9999 €.");
            } catch (Exception e) { errs.add("La tarifa debe ser un número (ej. 45.00)."); }
            try {
                int m = Integer.parseInt(txtMileage.getText().trim());
                if (m < 0) errs.add("El kilometraje no puede ser negativo.");
            } catch (Exception e) { errs.add("El kilometraje debe ser un número."); }

            if (cmbCategory.getValue() == null)     errs.add("Selecciona una categoría.");
            if (cmbFuel.getValue() == null)         errs.add("Selecciona un combustible.");
            if (cmbTransmission.getValue() == null) errs.add("Selecciona la transmisión.");
            if (cmbStatus.getValue() == null)       errs.add("Selecciona el estado.");
            // Ubicación es opcional

            if (!errs.isEmpty()) {
                ev.consume();   // block dialog closing
                AlertHelper.showError("Revisa el formulario",
                        "• " + String.join("\n• ", errs));
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                Vehicle v = isNew ? new Vehicle() : vehicle;
                v.setMake(txtMake.getText().trim());
                v.setModel(txtModel.getText().trim());
                try { v.setYear(Integer.parseInt(txtYear.getText().trim())); } catch (NumberFormatException e) { v.setYear(2020); }
                v.setLicensePlate(txtPlate.getText().trim().toUpperCase());
                v.setColor(txtColor.getText().trim());
                v.setCategory(cmbCategory.getValue());
                v.setFuelType(cmbFuel.getValue());
                v.setTransmission(cmbTransmission.getValue());
                try { v.setSeats(Integer.parseInt(txtSeats.getText().trim())); } catch (NumberFormatException e) { v.setSeats(5); }
                try { v.setDailyRate(new BigDecimal(txtRate.getText().trim().replace(",", "."))); } catch (NumberFormatException e) { v.setDailyRate(BigDecimal.ZERO); }
                try { v.setMileage(Integer.parseInt(txtMileage.getText().trim())); } catch (NumberFormatException e) { v.setMileage(0); }
                v.setStatus(cmbStatus.getValue());
                v.setImageUrl(txtImageUrl.getText().trim().isEmpty() ? null : txtImageUrl.getText().trim());
                // Ubicación: usar el texto del editor (permite valores personalizados)
                String loc = cmbLocation.getEditor().getText().trim();
                v.setCurrentLocation(loc.isEmpty() ? null : loc);
                v.setNotes(txtNotes.getText().trim());
                return v;
            }
            return null;
        });

        Optional<Vehicle> result = dialog.showAndWait();
        result.ifPresent(v -> {
            try {
                if (isNew) {
                    vehicleService.createVehicle(v);
                    AlertHelper.showInfo("Éxito", "Vehículo añadido correctamente.");
                } else {
                    vehicleService.updateVehicle(v);
                    AlertHelper.showInfo("Éxito", "Vehículo actualizado correctamente.");
                }
                loadVehicles();
            } catch (Exception e) {
                AlertHelper.showError("Error al guardar", e.getMessage());
            }
        });
    }
}
