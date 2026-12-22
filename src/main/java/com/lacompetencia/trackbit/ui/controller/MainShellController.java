package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.Config;
import com.lacompetencia.trackbit.security.Session;
import com.lacompetencia.trackbit.ui.component.MaterialSymbols;
import com.lacompetencia.trackbit.ui.nav.Navigator;
import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
    @FXML private Button logout;

    @FXML
    private void initialize() {
        centerTitle.setText(Config.CENTRO);
        centerName.setText(Config.CENTRO);
        MaterialSymbols.setGraphic(centerName, "school", "Centro educativo " + Config.CENTRO);
        account.setText(Session.get() == null ? "" : Session.get().nombre() + "\nCoordinación TIC");
        MaterialSymbols.setGraphic(logout, "logout", "Cerrar sesión");
    }

    public void showScreen(Screen screen) throws IOException {
        navItems.getChildren().clear();
        addNav("Inventario", "inventory_2", Screen.INVENTARIO, screen);
        addNav("Usuarios", "group", Screen.USUARIOS, screen);
        addNav("Préstamos", "assignment", Screen.PRESTAMOS, screen);
        addNav("Incidencias", "warning", Screen.INCIDENCIAS, screen);
        addNav("Informes", "summarize", Screen.INFORMES, screen);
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

    private void addNav(String text, String icon, Screen target, Screen active) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-item");
        if (target == active) button.getStyleClass().add("active");
        button.setMaxWidth(Double.MAX_VALUE);
        MaterialSymbols.setGraphic(button, icon, text);
        button.setOnAction(event -> Navigator.go(target));
        HBox item = new HBox(8, button);
        item.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(button, Priority.ALWAYS);
        if (target == active) {
            Label indicator = new Label("●");
            indicator.getStyleClass().add("nav-active-dot");
            item.getChildren().add(indicator);
        } else {
            Region spacer = new Region();
            item.getChildren().add(spacer);
        }
        navItems.getChildren().add(item);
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
