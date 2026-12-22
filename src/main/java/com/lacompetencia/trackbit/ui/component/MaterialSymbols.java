package com.lacompetencia.trackbit.ui.component;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/** Proporciona los Material Symbols usados por la interfaz. */
public final class MaterialSymbols {
    private static final Map<String, Integer> GLYPHS = Map.ofEntries(
            Map.entry("add_box", 0xE146),
            Map.entry("arrow_forward", 0xE5C8),
            Map.entry("assignment", 0xE85D),
            Map.entry("assignment_add", 0xF848),
            Map.entry("assignment_return", 0xE860),
            Map.entry("check", 0xE668),
            Map.entry("close", 0xE5CD),
            Map.entry("devices", 0xE326),
            Map.entry("edit", 0xF097),
            Map.entry("filter_alt", 0xEF4F),
            Map.entry("filter_list", 0xE152),
            Map.entry("group", 0xEA21),
            Map.entry("inventory_2", 0xE1A1),
            Map.entry("lock", 0xE899),
            Map.entry("login", 0xEA77),
            Map.entry("logout", 0xE9BA),
            Map.entry("person", 0xF0D3),
            Map.entry("person_add", 0xEA4D),
            Map.entry("picture_as_pdf", 0xE415),
            Map.entry("print", 0xE8AD),
            Map.entry("search", 0xEF7A),
            Map.entry("school", 0xE80C),
            Map.entry("shield", 0xE9E0),
            Map.entry("summarize", 0xF071),
            Map.entry("visibility", 0xE8F4),
            Map.entry("visibility_off", 0xE8F5),
            Map.entry("warning", 0xF083)
    );
    static {
        loadFont();
    }

    private MaterialSymbols() {}

    public static Label icon(String name) {
        Integer codePoint = GLYPHS.get(name);
        if (codePoint == null) throw new IllegalArgumentException("Icono Material Symbols desconocido: " + name);
        Label icon = new Label(new String(Character.toChars(codePoint)));
        icon.getStyleClass().add("material-symbol");
        icon.setAccessibleText(name.replace('_', ' '));
        icon.setMouseTransparent(true);
        return icon;
    }

    public static void setGraphic(Labeled control, String name, String accessibleText) {
        Label graphic = icon(name);
        graphic.getStyleClass().add("material-symbol-small");
        control.setGraphic(graphic);
        control.setGraphicTextGap(8);
        control.setAccessibleText(accessibleText);
    }

    public static void setCalendarIcon(DatePicker picker) {
        Runnable install = () -> {
            if (picker.getScene() == null) return;
            picker.applyCss();
            Node arrowButton = picker.lookup(".arrow-button");
            if (!(arrowButton instanceof Pane pane)) {
                throw new IllegalStateException("No se encuentra el botón del calendario");
            }
            Pane icon = new Pane();
            icon.setMinSize(24, 24);
            icon.setPrefSize(24, 24);
            icon.setMaxSize(24, 24);
            icon.setAccessibleText("Abrir calendario");
            icon.setMouseTransparent(true);

            SVGPath outline = new SVGPath();
            outline.setContent("M5 5H19V20H5ZM4 9H20M8 3V7M16 3V7");
            outline.getStyleClass().add("calendar-symbol-outline");
            icon.getChildren().add(outline);
            for (double y : new double[]{12.5, 16.5}) {
                for (double x : new double[]{8, 12, 16}) {
                    Circle day = new Circle(x, y, 0.7);
                    day.getStyleClass().add("calendar-symbol-dot");
                    icon.getChildren().add(day);
                }
            }
            pane.getChildren().setAll(icon);
        };
        picker.sceneProperty().addListener((observable, previous, scene) -> {
            if (scene != null) Platform.runLater(install);
        });
        if (picker.getScene() != null) Platform.runLater(install);
    }

    private static void loadFont() {
        InputStream resource = MaterialSymbols.class.getResourceAsStream(
                "/com/lacompetencia/trackbit/fonts/MaterialSymbolsRounded.ttf");
        if (resource == null) throw new IllegalStateException("No se encuentra la fuente Material Symbols Rounded");
        try (resource) {
            Font font = Font.loadFont(resource, 20);
            if (font == null) throw new IllegalStateException("No se pudo cargar Material Symbols Rounded");
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer Material Symbols Rounded", ex);
        }
    }
}
