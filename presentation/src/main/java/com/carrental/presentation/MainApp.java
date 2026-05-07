package com.carrental.presentation;

import atlantafx.base.theme.PrimerLight;
import com.carrental.infrastructure.CarRentalApplication;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Objects;

public class MainApp extends Application {

    public static ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        springContext = SpringApplication.run(CarRentalApplication.class);
        com.carrental.presentation.controllers.MainApp.springContext = springContext;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        // Always start at the login screen
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
        loader.setControllerFactory(springContext::getBean);

        Scene scene = new Scene(loader.load(), 480, 600);
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/css/styles.css")).toExternalForm());

        primaryStage.setTitle("CarFleet ERP — Iniciar Sesión");
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(560);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        springContext.close();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
