package com.carrental.presentation.controllers;

import com.carrental.core.domain.Customer;
import com.carrental.core.domain.Reservation;
import com.carrental.core.services.CustomerService;
import com.carrental.core.services.ReservationService;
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
import javafx.scene.layout.VBox;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

@Component
public class CRMController implements Initializable {

    @FXML private TextField txtSearch;
    @FXML private TableView<Customer> tblCustomers;
    @FXML private TableColumn<Customer, String> colName;
    @FXML private TableColumn<Customer, String> colEmail;
    @FXML private TableColumn<Customer, String> colPhone;
    @FXML private TableColumn<Customer, String> colLicense;
    @FXML private TableColumn<Customer, String> colLicenseExpiry;
    @FXML private TableColumn<Customer, String> colLoyalty;
    @FXML private TableColumn<Customer, String> colCity;
    @FXML private TableColumn<Customer, String> colRentals;
    @FXML private Label lblCount;
    @FXML private Label lblTotalCustomers;

    @FXML private VBox pnlCustomerDetail;
    @FXML private Label lblDetailName;
    @FXML private Label lblDetailEmail;
    @FXML private Label lblDetailPhone;
    @FXML private Label lblDetailAddress;
    @FXML private Label lblDetailLicense;
    @FXML private Label lblDetailLoyalty;
    @FXML private Label lblDetailMember;
    @FXML private TableView<Reservation> tblRentalHistory;
    @FXML private TableColumn<Reservation, String> colHistoryNum;
    @FXML private TableColumn<Reservation, String> colHistoryVehicle;
    @FXML private TableColumn<Reservation, String> colHistoryStart;
    @FXML private TableColumn<Reservation, String> colHistoryEnd;
    @FXML private TableColumn<Reservation, String> colHistoryStatus;
    @FXML private TableColumn<Reservation, String> colHistoryAmount;

    private final CustomerService customerService;
    private final ReservationService reservationService;

    private ObservableList<Customer> customerList = FXCollections.observableArrayList();
    private FilteredList<Customer> filteredList;

    public CRMController(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        setupSearch();
        setupDetailPanel();
        loadCustomers();
    }

    private void setupTable() {
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFullName()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colPhone.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        colLicense.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDriverLicense()));
        colLicenseExpiry.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getLicenseExpiry())));
        colLoyalty.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getLoyaltyPoints() + " pts"));
        colCity.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCity() != null ? d.getValue().getCity() : "—"));
        colRentals.setCellValueFactory(d -> {
            long count = reservationService.findByCustomerId(d.getValue().getId()).size();
            return new SimpleStringProperty(String.valueOf(count));
        });

        colLicenseExpiry.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                Customer c = getTableRow() != null ? (Customer) getTableRow().getItem() : null;
                if (c != null && c.getLicenseExpiry() != null && !c.isLicenseValid()) {
                    setStyle("-fx-text-fill: #cf222e; -fx-font-weight: bold;");
                } else {
                    setStyle("");
                }
            }
        });

        tblCustomers.setPlaceholder(new Label("No se encontraron clientes."));
        tblCustomers.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) showCustomerDetail(n);
        });
    }

    private void setupSearch() {
        filteredList = new FilteredList<>(customerList, p -> true);
        txtSearch.textProperty().addListener((obs, o, n) -> applySearch());
        tblCustomers.setItems(filteredList);
    }

    private void applySearch() {
        String search = txtSearch.getText().toLowerCase().trim();
        filteredList.setPredicate(c -> search.isEmpty()
                || c.getFullName().toLowerCase().contains(search)
                || c.getEmail().toLowerCase().contains(search)
                || c.getPhone().toLowerCase().contains(search)
                || c.getDriverLicense().toLowerCase().contains(search)
                || (c.getCity() != null && c.getCity().toLowerCase().contains(search)));
        lblCount.setText(filteredList.size() + " cliente(s)");
    }

    private void setupDetailPanel() {
        colHistoryNum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getReservationNumber()));
        colHistoryVehicle.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getVehicle() != null ? d.getValue().getVehicle().getFullName() : ""));
        colHistoryStart.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getStartDate())));
        colHistoryEnd.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getEndDate())));
        colHistoryStatus.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().getDisplayName() : ""));
        colHistoryAmount.setCellValueFactory(d -> new SimpleStringProperty(
                CurrencyFormatter.format(d.getValue().getTotalAmount())));

        showEmptyDetail();
    }

    private void showEmptyDetail() {
        pnlCustomerDetail.setVisible(true);
        lblDetailName.setText("Selecciona un cliente");
        lblDetailEmail.setText("—");
        lblDetailPhone.setText("—");
        lblDetailAddress.setText("—");
        lblDetailLicense.setText("—");
        lblDetailLoyalty.setText("—");
        lblDetailMember.setText("—");
        tblRentalHistory.setItems(FXCollections.observableArrayList());
    }

    private void showCustomerDetail(Customer c) {
        pnlCustomerDetail.setVisible(true);
        lblDetailName.setText(c.getFullName());
        lblDetailEmail.setText(c.getEmail());
        lblDetailPhone.setText(c.getPhone());
        lblDetailAddress.setText((c.getAddress() != null ? c.getAddress() : "") +
                (c.getCity() != null ? ", " + c.getCity() : "") +
                (c.getCountry() != null ? ", " + c.getCountry() : ""));
        lblDetailLicense.setText(c.getDriverLicense() +
                (c.getLicenseExpiry() != null ? " (caduca " + c.getLicenseExpiry() + ")" : ""));
        lblDetailLoyalty.setText(c.getLoyaltyPoints() + " puntos");
        lblDetailMember.setText("Cliente desde: " +
                (DateFormatter.formatLong(c.getCreatedAt() != null ? c.getCreatedAt().toLocalDate() : null)));

        List<Reservation> history = reservationService.findByCustomerId(c.getId());
        tblRentalHistory.setItems(FXCollections.observableArrayList(history));
    }

    @FXML
    public void loadCustomers() {
        customerList.setAll(customerService.findAll());
        applySearch();
        lblTotalCustomers.setText(String.valueOf(customerService.count()));
        if (!filteredList.isEmpty()) {
            tblCustomers.getSelectionModel().selectFirst();
        } else {
            showEmptyDetail();
        }
    }

    @FXML
    private void onAddCustomer() {
        showCustomerDialog(null);
    }

    @FXML
    private void onEditCustomer() {
        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona un cliente para editar."); return; }
        showCustomerDialog(selected);
    }

    @FXML
    private void onDeleteCustomer() {
        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona un cliente para eliminar."); return; }
        if (AlertHelper.showConfirm("Eliminar Cliente", "¿Eliminar al cliente " + selected.getFullName() + "?")) {
            try {
                customerService.deleteCustomer(selected.getId());
                loadCustomers();
                showEmptyDetail();
            } catch (Exception e) { AlertHelper.showError("Error al eliminar", e.getMessage()); }
        }
    }

    private void showCustomerDialog(Customer customer) {
        boolean isNew = customer == null;
        Dialog<Customer> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Añadir Cliente" : "Editar Cliente");

        ButtonType saveBtn = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = DialogGrid.create();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField txtFirst   = new TextField(isNew ? "" : customer.getFirstName());
        TextField txtLast    = new TextField(isNew ? "" : customer.getLastName());
        TextField txtEmail   = new TextField(isNew ? "" : customer.getEmail());
        TextField txtPhone   = new TextField(isNew ? "" : customer.getPhone());
        TextField txtAddress = new TextField(isNew || customer.getAddress() == null ? "" : customer.getAddress());
        TextField txtCity    = new TextField(isNew || customer.getCity() == null ? "" : customer.getCity());
        TextField txtCountry = new TextField(isNew || customer.getCountry() == null ? "" : customer.getCountry());
        TextField txtLicense = new TextField(isNew ? "" : customer.getDriverLicense());
        DatePicker dpExpiry  = new DatePicker(isNew || customer.getLicenseExpiry() == null ? LocalDate.now().plusYears(3) : customer.getLicenseExpiry());
        DatePicker dpDOB     = new DatePicker(isNew || customer.getDateOfBirth() == null ? LocalDate.of(1990,1,1) : customer.getDateOfBirth());
        TextArea  txtNotes   = new TextArea(isNew || customer.getNotes() == null ? "" : customer.getNotes());
        txtNotes.setPrefRowCount(2);

        int row = 0;
        grid.add(new Label("Nombre:"),       0, row); grid.add(txtFirst,   1, row++);
        grid.add(new Label("Apellidos:"),        0, row); grid.add(txtLast,    1, row++);
        grid.add(new Label("Email:"),            0, row); grid.add(txtEmail,   1, row++);
        grid.add(new Label("Teléfono:"),            0, row); grid.add(txtPhone,   1, row++);
        grid.add(new Label("Dirección:"),          0, row); grid.add(txtAddress, 1, row++);
        grid.add(new Label("Ciudad:"),             0, row); grid.add(txtCity,    1, row++);
        grid.add(new Label("País:"),          0, row); grid.add(txtCountry, 1, row++);
        grid.add(new Label("DNI / Carnet:"),   0, row); grid.add(txtLicense, 1, row++);
        grid.add(new Label("Caducidad Carnet:"),   0, row); grid.add(dpExpiry,   1, row++);
        grid.add(new Label("Fecha Nacimiento:"),    0, row); grid.add(dpDOB,      1, row++);
        grid.add(new Label("Notas:"),            0, row); grid.add(txtNotes,   1, row);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(480);

        com.carrental.presentation.util.SaveButtonGuard.install(dialog, saveBtn, () -> {
            java.util.List<String> errs = new java.util.ArrayList<>();
            if (txtFirst.getText().trim().isEmpty())   errs.add("El nombre es obligatorio.");
            if (txtLast.getText().trim().isEmpty())    errs.add("Los apellidos son obligatorios.");
            String email = txtEmail.getText().trim();
            if (email.isEmpty())                       errs.add("El email es obligatorio.");
            else if (!email.matches("^[\\w.!#$%&'*+/=?^_`{|}~-]+@[\\w-]+(?:\\.[\\w-]+)+$"))
                errs.add("El email no tiene un formato válido.");
            if (txtPhone.getText().trim().isEmpty())   errs.add("El teléfono es obligatorio.");
            if (txtLicense.getText().trim().isEmpty()) errs.add("El DNI/carnet es obligatorio.");
            if (dpExpiry.getValue() == null)           errs.add("Falta la caducidad del carnet.");
            else if (dpExpiry.getValue().isBefore(java.time.LocalDate.now()))
                errs.add("El carnet ya está caducado.");
            if (dpDOB.getValue() == null)              errs.add("Falta la fecha de nacimiento.");
            else if (java.time.Period.between(dpDOB.getValue(), java.time.LocalDate.now()).getYears() < 18)
                errs.add("El cliente debe ser mayor de edad.");
            return errs;
        });

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                Customer c = isNew ? new Customer() : customer;
                c.setFirstName(txtFirst.getText().trim());
                c.setLastName(txtLast.getText().trim());
                c.setEmail(txtEmail.getText().trim());
                c.setPhone(txtPhone.getText().trim());
                c.setAddress(txtAddress.getText().trim());
                c.setCity(txtCity.getText().trim());
                c.setCountry(txtCountry.getText().trim());
                c.setDriverLicense(txtLicense.getText().trim().toUpperCase());
                c.setLicenseExpiry(dpExpiry.getValue());
                c.setDateOfBirth(dpDOB.getValue());
                c.setNotes(txtNotes.getText().trim());
                return c;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            try {
                if (isNew) customerService.createCustomer(c);
                else       customerService.updateCustomer(c);
                loadCustomers();
                AlertHelper.showInfo("Guardado", "Cliente guardado correctamente.");
            } catch (Exception e) { AlertHelper.showError("Error al guardar", e.getMessage()); }
        });
    }
}
