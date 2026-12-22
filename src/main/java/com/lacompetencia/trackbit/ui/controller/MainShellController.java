package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.Config;
import com.lacompetencia.trackbit.security.Session;
import com.lacompetencia.trackbit.ui.nav.Navigator;
import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

/** Controla la navegación y el marco común de las pantallas de gestión. */
public final class MainShellController {
    @FXML private VBox navItems;
    @FXML private StackPane screenHost;
    @FXML private Label route;
    @FXML private Label centerName;
    @FXML private Label centerTitle;
    @FXML private Label account;

    @FXML
    private void initialize() {
        centerTitle.setText(Config.CENTRO);
        centerName.setText("●  " + Config.CENTRO);
        account.setText(Session.get() == null ? "" : Session.get().nombre() + "\nCoordinación TIC");
    }

    public void showScreen(Screen screen) throws IOException {
        navItems.getChildren().clear();
        addNav("Inventario", Screen.INVENTARIO, screen);
        addNav("Usuarios", Screen.USUARIOS, screen);
        addNav("Préstamos", Screen.PRESTAMOS, screen);
        addNav("Incidencias", Screen.INCIDENCIAS, screen);
        addNav("Informes", Screen.INFORMES, screen);
        route.setText(" › " + nombre(screen));

        FXMLLoader loader = new FXMLLoader(getClass().getResource(view(screen)));
        Parent content = loader.load();
        screenHost.getChildren().setAll(content);
    }

    @FXML
    private void irInventario() {
        Navigator.go(Screen.INVENTARIO);
    }

    @FXML
    private void cerrarSesion() {
        Session.clear();
        Navigator.go(Screen.ACCESO);
    }

    private void addNav(String text, Screen target, Screen active) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-item");
        if (target == active) button.getStyleClass().add("active");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> Navigator.go(target));
        navItems.getChildren().add(button);
    }

    private static String view(Screen screen) {
        return switch (screen) {
            case INVENTARIO -> "/com/lacompetencia/trackbit/view/inventario.fxml";
            case USUARIOS -> "/com/lacompetencia/trackbit/view/usuarios.fxml";
            case PRESTAMOS -> "/com/lacompetencia/trackbit/view/prestamos.fxml";
            case INCIDENCIAS -> "/com/lacompetencia/trackbit/view/incidencias.fxml";
            case INFORMES -> "/com/lacompetencia/trackbit/view/informes.fxml";
            default -> throw new IllegalArgumentException("La pantalla no pertenece al área de gestión");
        };
    }

    private static String nombre(Screen screen) {
        return switch (screen) {
            case INVENTARIO -> "Inventario";
            case USUARIOS -> "Usuarios";
            case PRESTAMOS -> "Préstamos";
            case INCIDENCIAS -> "Incidencias";
            case INFORMES -> "Informes";
            default -> "Acceso";
        };
    }
}
