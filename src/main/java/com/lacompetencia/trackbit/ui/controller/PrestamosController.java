package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

/** Inicializa la vista de préstamos. */
public final class PrestamosController {
    @FXML private StackPane root;

    @FXML
    private void initialize() {
        root.getChildren().setAll(ScreenFactory.create(Screen.PRESTAMOS));
    }
}
