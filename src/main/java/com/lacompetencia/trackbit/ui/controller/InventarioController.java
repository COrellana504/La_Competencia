package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

/** Inicializa la vista de inventario. */
public final class InventarioController {
    @FXML private StackPane root;

    @FXML
    private void initialize() {
        root.getChildren().setAll(ScreenFactory.create(Screen.INVENTARIO));
    }
}
