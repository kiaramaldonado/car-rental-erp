package com.carrental.presentation.controllers;

import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.enums.InvoiceStatus;
import com.carrental.core.domain.enums.ReservationStatus;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.services.CustomerService;
import com.carrental.core.services.InvoiceService;
import com.carrental.core.services.ReservationService;
import com.carrental.core.services.VehicleService;
import com.carrental.presentation.util.CurrencyFormatter;
import com.carrental.presentation.util.DateFormatter;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

@Component
public class DashboardController implements Initializable {

    @FXML private Label lblTotalVehicles;
    @FXML private Label lblAvailableVehicles;
    @FXML private Label lblActiveReservations;
    @FXML private Label lblMonthRevenue;
    @FXML private Label lblTotalCustomers;
    @FXML private Label lblOverdueInvoices;
    @FXML private Label lblInMaintenance;
    @FXML private Label lblTodayCheckouts;

    @FXML private TableView<Reservation> tblRecentReservations;
    @FXML private TableColumn<Reservation, String> colResNumber;
    @FXML private TableColumn<Reservation, String> colResCustomer;
    @FXML private TableColumn<Reservation, String> colResVehicle;
    @FXML private TableColumn<Reservation, String> colResStatus;
    @FXML private TableColumn<Reservation, String> colResStart;
    @FXML private TableColumn<Reservation, String> colResEnd;
    @FXML private TableColumn<Reservation, String> colResAmount;

    @FXML private PieChart fleetPieChart;
    @FXML private BarChart<String, Number> revenueBarChart;

    private final VehicleService vehicleService;
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final InvoiceService invoiceService;

    public DashboardController(VehicleService vehicleService,
                                CustomerService customerService,
                                ReservationService reservationService,
                                InvoiceService invoiceService) {
        this.vehicleService = vehicleService;
        this.customerService = customerService;
        this.reservationService = reservationService;
        this.invoiceService = invoiceService;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTable();
        loadData();
    }

    private void setupTable() {
        colResNumber.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getReservationNumber()));
        colResCustomer.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCustomer() != null ? data.getValue().getCustomer().getFullName() : ""));
        colResVehicle.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getVehicle() != null ? data.getValue().getVehicle().getFullName() : ""));
        colResStatus.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatus() != null ? data.getValue().getStatus().getDisplayName() : ""));
        colResStart.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(DateFormatter.format(data.getValue().getStartDate())));
        colResEnd.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(DateFormatter.format(data.getValue().getEndDate())));
        colResAmount.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        CurrencyFormatter.format(data.getValue().getTotalAmount())));

        tblRecentReservations.setPlaceholder(new Label("No hay reservas recientes."));
    }

    @FXML
    public void loadData() {
        Platform.runLater(this::refreshDashboard);
    }

    private void refreshDashboard() {
        // Stat cards
        List<com.carrental.core.domain.Vehicle> allVehicles = vehicleService.findAll();
        lblTotalVehicles.setText(String.valueOf(allVehicles.size()));
        lblAvailableVehicles.setText(String.valueOf(vehicleService.countByStatus(VehicleStatus.AVAILABLE)));
        lblActiveReservations.setText(String.valueOf(reservationService.countByStatus(ReservationStatus.ACTIVE)));
        lblTotalCustomers.setText(String.valueOf(customerService.count()));
        lblOverdueInvoices.setText(String.valueOf(invoiceService.countByStatus(InvoiceStatus.OVERDUE)));
        lblInMaintenance.setText(String.valueOf(vehicleService.countByStatus(VehicleStatus.IN_MAINTENANCE)));

        // Month revenue
        LocalDate now = LocalDate.now();
        BigDecimal monthRevenue = invoiceService.getRevenueForMonth(now.getYear(), now.getMonthValue());
        lblMonthRevenue.setText(CurrencyFormatter.format(monthRevenue));

        // Today's checkouts
        long todayCheckouts = reservationService.findByDateRange(now, now).stream()
                .filter(r -> r.getStatus() == ReservationStatus.ACTIVE || r.getStatus() == ReservationStatus.CONFIRMED)
                .count();
        lblTodayCheckouts.setText(String.valueOf(todayCheckouts));

        // Recent reservations table
        List<Reservation> recent = reservationService.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(10)
                .toList();
        tblRecentReservations.setItems(FXCollections.observableArrayList(recent));

        // Fleet pie chart
        long available = vehicleService.countByStatus(VehicleStatus.AVAILABLE);
        long rented = vehicleService.countByStatus(VehicleStatus.RENTED);
        long reserved = vehicleService.countByStatus(VehicleStatus.RESERVED);
        long maintenance = vehicleService.countByStatus(VehicleStatus.IN_MAINTENANCE);

        fleetPieChart.setData(FXCollections.observableArrayList(
                new PieChart.Data("Disponibles (" + available + ")", available),
                new PieChart.Data("Alquilados (" + rented + ")", rented),
                new PieChart.Data("Reservados (" + reserved + ")", reserved),
                new PieChart.Data("Mantenimiento (" + maintenance + ")", maintenance)
        ));
        fleetPieChart.setLegendVisible(true);
        fleetPieChart.setLabelsVisible(true);

        // Revenue bar chart (last 6 months)
        revenueBarChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Ingresos");
        Locale es = new Locale("es", "ES");
        for (int i = 5; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            BigDecimal revenue = invoiceService.getRevenueForMonth(month.getYear(), month.getMonthValue());
            String monthLabel = month.getMonth().getDisplayName(TextStyle.SHORT, es)
                    + " " + month.getYear();
            series.getData().add(new XYChart.Data<>(monthLabel, revenue.doubleValue()));
        }
        revenueBarChart.getData().add(series);
    }
}
