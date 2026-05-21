package com.carrental.presentation.controllers;

import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.enums.InvoiceStatus;
import com.carrental.core.domain.enums.PaymentMethod;
import com.carrental.core.domain.enums.Permission;
import com.carrental.core.services.InvoiceService;
import com.carrental.core.services.ReservationService;
import com.carrental.presentation.session.UserSession;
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

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
public class BillingController implements Initializable {

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private TableView<Invoice> tblInvoices;
    @FXML private TableColumn<Invoice, String> colInvoiceNum;
    @FXML private TableColumn<Invoice, String> colCustomer;
    @FXML private TableColumn<Invoice, String> colReservation;
    @FXML private TableColumn<Invoice, String> colIssueDate;
    @FXML private TableColumn<Invoice, String> colDueDate;
    @FXML private TableColumn<Invoice, String> colSubtotal;
    @FXML private TableColumn<Invoice, String> colTax;
    @FXML private TableColumn<Invoice, String> colTotal;
    @FXML private TableColumn<Invoice, String> colStatus;
    @FXML private TableColumn<Invoice, String> colPaymentMethod;
    @FXML private Button btnGenerate;
    @FXML private Button btnSend;
    @FXML private Button btnMarkPaid;
    @FXML private Button btnCancel;
    @FXML private Label lblTotalRevenue;
    @FXML private Label lblPaidCount;
    @FXML private Label lblOverdueCount;
    @FXML private Label lblCount;

    private final InvoiceService invoiceService;
    private final ReservationService reservationService;
    private final UserSession session;

    private ObservableList<Invoice> invoiceList = FXCollections.observableArrayList();
    private FilteredList<Invoice> filteredList;

    public BillingController(InvoiceService invoiceService,
                              ReservationService reservationService,
                              UserSession session) {
        this.invoiceService = invoiceService;
        this.reservationService = reservationService;
        this.session = session;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupFilters();
        setupTable();
        setupSearch();
        applyPermissions();
        loadInvoices();
    }

    private void applyPermissions() {
        boolean canManage = session.has(Permission.MANAGE_BILLING);
        btnGenerate.setDisable(!canManage);
        btnSend.setDisable(!canManage);
        btnMarkPaid.setDisable(!canManage);
        btnCancel.setDisable(!canManage);
    }

    private void setupFilters() {
        cmbStatusFilter.setItems(FXCollections.observableArrayList(
                "Todos", "Borrador", "Enviada", "Pagada", "Vencida", "Cancelada", "Reembolsada"));
        cmbStatusFilter.getSelectionModel().selectFirst();
        cmbStatusFilter.setOnAction(e -> applyFilters());
    }

    private void setupTable() {
        colInvoiceNum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getInvoiceNumber()));
        colCustomer.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getReservation() != null && d.getValue().getReservation().getCustomer() != null
                        ? d.getValue().getReservation().getCustomer().getFullName() : ""));
        colReservation.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getReservation() != null ? d.getValue().getReservation().getReservationNumber() : ""));
        colIssueDate.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getIssueDate())));
        colDueDate.setCellValueFactory(d -> new SimpleStringProperty(
                DateFormatter.format(d.getValue().getDueDate())));
        colSubtotal.setCellValueFactory(d -> new SimpleStringProperty(CurrencyFormatter.format(d.getValue().getSubtotal())));
        colTax.setCellValueFactory(d -> new SimpleStringProperty(CurrencyFormatter.format(d.getValue().getTaxAmount())));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(CurrencyFormatter.format(d.getValue().getTotal())));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().getDisplayName() : ""));
        colPaymentMethod.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPaymentMethod() != null ? d.getValue().getPaymentMethod().getDisplayName() : "—"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                String color = switch (item) {
                    case "Pagada"      -> "#1a7f37";
                    case "Enviada"      -> "#0969da";
                    case "Vencida"   -> "#cf222e";
                    case "Cancelada" -> "#6e7781";
                    default          -> "#9a6700";
                };
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });
        tblInvoices.setPlaceholder(new Label("No se encontraron facturas."));
    }

    private void setupSearch() {
        filteredList = new FilteredList<>(invoiceList, p -> true);
        txtSearch.textProperty().addListener((obs, o, n) -> applyFilters());
        tblInvoices.setItems(filteredList);
    }

    private void applyFilters() {
        String search = txtSearch.getText().toLowerCase().trim();
        String statusFilter = cmbStatusFilter.getValue();
        filteredList.setPredicate(i -> {
            boolean matchSearch = search.isEmpty()
                    || (i.getInvoiceNumber() != null && i.getInvoiceNumber().toLowerCase().contains(search))
                    || (i.getReservation() != null && i.getReservation().getCustomer() != null
                        && i.getReservation().getCustomer().getFullName().toLowerCase().contains(search));
            boolean matchStatus = "Todos".equals(statusFilter)
                    || (i.getStatus() != null && i.getStatus().getDisplayName().equals(statusFilter));
            return matchSearch && matchStatus;
        });
        lblCount.setText(filteredList.size() + " factura(s)");
    }

    @FXML
    public void loadInvoices() {
        invoiceList.setAll(invoiceService.findAll());
        applyFilters();
        refreshStats();
    }

    private void refreshStats() {
        lblTotalRevenue.setText(CurrencyFormatter.format(invoiceService.getTotalRevenue()));
        lblPaidCount.setText(String.valueOf(invoiceService.countByStatus(InvoiceStatus.PAID)));
        lblOverdueCount.setText(String.valueOf(invoiceService.countByStatus(InvoiceStatus.OVERDUE)));
    }

    @FXML
    private void onGenerateInvoice() {
        List<Reservation> reservations = reservationService.findAll().stream()
                .filter(r -> r.getStatus().name().equals("COMPLETED") || r.getStatus().name().equals("ACTIVE"))
                .toList();

        if (reservations.isEmpty()) {
            AlertHelper.showInfo("Sin reservas", "No hay reservas activas o completadas para facturar.");
            return;
        }

        ChoiceDialog<Reservation> dialog = new ChoiceDialog<>(reservations.get(0), reservations);
        dialog.setTitle("Generar Factura");
        dialog.setHeaderText("Selecciona una reserva para facturar:");
        dialog.setContentText("Reserva:");

        dialog.getItems().clear();
        dialog.getItems().addAll(reservations);

        ComboBox<Reservation> combo = new ComboBox<>(FXCollections.observableArrayList(reservations));
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Reservation r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty || r == null ? null : r.getReservationNumber() + " — " +
                        (r.getCustomer() != null ? r.getCustomer().getFullName() : "") + " — " +
                        CurrencyFormatter.format(r.getTotalAmount()));
            }
        });
        combo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Reservation r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty || r == null ? null : r.getReservationNumber());
            }
        });
        combo.getSelectionModel().selectFirst();

        Dialog<Reservation> d2 = new Dialog<>();
        d2.setTitle("Generar Factura");
        d2.setHeaderText("Selecciona reserva:");
        ButtonType generateBtn = new ButtonType("Generar", ButtonBar.ButtonData.OK_DONE);
        d2.getDialogPane().getButtonTypes().addAll(generateBtn, ButtonType.CANCEL);
        GridPane grid = DialogGrid.create();
        grid.setPadding(new Insets(20));
        grid.setHgap(12); grid.setVgap(12);
        grid.add(new Label("Reserva:"), 0, 0);
        grid.add(combo, 1, 0);
        d2.getDialogPane().setContent(grid);
        d2.getDialogPane().setPrefWidth(480);
        d2.setResultConverter(btn -> btn == generateBtn ? combo.getValue() : null);

        d2.showAndWait().ifPresent(res -> {
            try {
                invoiceService.createFromReservation(res.getId());
                loadInvoices();
                AlertHelper.showInfo("Generada", "Factura generada correctamente.");
            } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
        });
    }

    @FXML
    private void onMarkPaid() {
        Invoice selected = tblInvoices.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una factura para marcar como pagada."); return; }

        Dialog<PaymentMethod> dialog = new Dialog<>();
        dialog.setTitle("Marcar como Pagada");
        dialog.setHeaderText("Registrar pago de " + selected.getInvoiceNumber());
        ButtonType okBtn = new ButtonType("Confirmar Pago", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okBtn, ButtonType.CANCEL);

        GridPane grid = DialogGrid.create();
        grid.setPadding(new Insets(20)); grid.setHgap(12); grid.setVgap(12);
        ComboBox<PaymentMethod> cmbMethod = new ComboBox<>(FXCollections.observableArrayList(PaymentMethod.values()));
        cmbMethod.getSelectionModel().selectFirst();
        DatePicker dpPayment = new DatePicker(LocalDate.now());
        grid.add(new Label("Método de Pago:"), 0, 0); grid.add(cmbMethod, 1, 0);
        grid.add(new Label("Fecha de Pago:"),   0, 1); grid.add(dpPayment, 1, 1);
        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> btn == okBtn ? cmbMethod.getValue() : null);

        dialog.showAndWait().ifPresent(method -> {
            try {
                invoiceService.markAsPaid(selected.getId(), method, dpPayment.getValue());
                loadInvoices();
                AlertHelper.showInfo("Pagada", "Factura marcada como pagada.");
            } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
        });
    }

    @FXML
    private void onSendInvoice() {
        Invoice selected = tblInvoices.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una factura para enviar."); return; }
        try {
            invoiceService.sendInvoice(selected.getId());
            loadInvoices();
            AlertHelper.showInfo("Enviada", "Estado de factura actualizado a Enviada.");
        } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
    }

    @FXML
    private void onCancelInvoice() {
        Invoice selected = tblInvoices.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showInfo("Sin selección", "Selecciona una factura para cancelar."); return; }
        if (AlertHelper.showConfirm("Cancelar Factura", "¿Cancelar la factura " + selected.getInvoiceNumber() + "?")) {
            try {
                invoiceService.cancelInvoice(selected.getId());
                loadInvoices();
            } catch (Exception e) { AlertHelper.showError("Error", e.getMessage()); }
        }
    }

    /**
     * Opens the selected invoice in the system browser as a printable HTML.
     * From there the user can hit Cmd-P / Ctrl-P and "Save as PDF" — works
     * cross-platform with no PDF library dependency.
     */
    @FXML
    private void onViewInvoice() {
        Invoice selected = tblInvoices.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showInfo("Sin selección", "Selecciona una factura para ver.");
            return;
        }
        try {
            // Reload via service to ensure the invoice items + reservation graph
            // are fully fetched (defensive against any lazy proxy issue).
            Invoice fresh = invoiceService.findById(selected.getId())
                    .orElseThrow(() -> new IllegalStateException("Factura no encontrada"));
            java.io.File html = com.carrental.presentation.util.InvoiceHtmlRenderer.renderToTempFile(fresh);

            // Open in the system browser (works on macOS / Windows / most Linux)
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(html.toURI());
            }
            AlertHelper.showInfo("Factura guardada",
                    "Se ha guardado en tu carpeta de Descargas:\n\n"
                  + html.getAbsolutePath()
                  + "\n\nDesde el navegador, pulsa Cmd-P (Mac) o Ctrl-P (Windows/Linux) "
                  + "para guardarla como PDF.");
        } catch (Exception e) {
            AlertHelper.showError("Error al abrir factura", e.getMessage());
        }
    }
}
