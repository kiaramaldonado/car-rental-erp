package com.carrental.presentation.util;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight form-validation helper for JavaFX dialogs.
 *
 * Usage pattern in a controller:
 *
 *   FormValidator v = new FormValidator();
 *   v.attachErrorLabel(grid, txtMake,  "errMake");   // adds a red label cell below the field
 *   ...
 *   v.requireNonBlank(txtMake.getText(),   "errMake",  "La marca es obligatoria.");
 *   v.requireInt(txtYear.getText(),        "errYear",  "El año debe ser un número.",   1980, 2030);
 *   v.requireDecimal(txtRate.getText(),    "errRate",  "Tarifa no válida (>= 0).",     BigDecimal.ZERO, new BigDecimal("9999"));
 *
 *   if (!v.commit()) return null;   // shows the errors, blocks the dialog from closing
 */
public class FormValidator {

    private final Map<String, Label> errorLabels = new LinkedHashMap<>();
    private final List<Error> errors = new ArrayList<>();

    private record Error(String key, String message) {}

    /**
     * Attaches a red error Label immediately below a given input node, in the
     * same GridPane. Returns the created Label so callers can keep a reference.
     */
    public Label attachErrorLabel(GridPane grid, Node inputAfterWhich, String key) {
        Label lbl = new Label();
        lbl.setStyle("-fx-text-fill: #cf222e; -fx-font-size: 11px;");
        lbl.setWrapText(true);
        lbl.setManaged(false);
        lbl.setVisible(false);
        errorLabels.put(key, lbl);

        // Insert after the input node in the next row, column 1
        Integer rowIdx = GridPane.getRowIndex(inputAfterWhich);
        if (rowIdx == null) rowIdx = 0;
        // Shift all rows below this one down by 1
        for (Node n : new ArrayList<>(grid.getChildren())) {
            Integer r = GridPane.getRowIndex(n);
            if (r != null && r > rowIdx) GridPane.setRowIndex(n, r + 1);
        }
        grid.add(lbl, 1, rowIdx + 1);
        return lbl;
    }

    /* ── Validation rules ────────────────────────────────────────────────── */

    public void requireNonBlank(String value, String key, String message) {
        if (value == null || value.trim().isEmpty()) errors.add(new Error(key, message));
    }

    public void requireEmail(String value, String key, String message) {
        if (value == null || !value.matches("^[\\w.!#$%&'*+/=?^_`{|}~-]+@[\\w-]+(?:\\.[\\w-]+)+$"))
            errors.add(new Error(key, message));
    }

    public Integer requireInt(String value, String key, String message, int min, int max) {
        if (value == null || value.trim().isEmpty()) {
            errors.add(new Error(key, message));
            return null;
        }
        try {
            int n = Integer.parseInt(value.trim());
            if (n < min || n > max) {
                errors.add(new Error(key, message));
                return null;
            }
            return n;
        } catch (NumberFormatException e) {
            errors.add(new Error(key, message));
            return null;
        }
    }

    public BigDecimal requireDecimal(String value, String key, String message,
                                      BigDecimal min, BigDecimal max) {
        if (value == null || value.trim().isEmpty()) {
            errors.add(new Error(key, message));
            return null;
        }
        try {
            BigDecimal n = new BigDecimal(value.trim().replace(",", "."));
            if (n.compareTo(min) < 0 || n.compareTo(max) > 0) {
                errors.add(new Error(key, message));
                return null;
            }
            return n;
        } catch (NumberFormatException e) {
            errors.add(new Error(key, message));
            return null;
        }
    }

    public void requireNonNull(Object value, String key, String message) {
        if (value == null) errors.add(new Error(key, message));
    }

    public void requireTrue(boolean condition, String key, String message) {
        if (!condition) errors.add(new Error(key, message));
    }

    /* ── Result ──────────────────────────────────────────────────────────── */

    /**
     * Applies all collected errors to their corresponding labels.
     * Returns true if the form has no errors (safe to proceed).
     */
    public boolean commit() {
        // Hide all previous errors first
        errorLabels.values().forEach(l -> { l.setManaged(false); l.setVisible(false); });

        for (Error e : errors) {
            Label lbl = errorLabels.get(e.key());
            if (lbl != null) {
                lbl.setText(e.message());
                lbl.setManaged(true);
                lbl.setVisible(true);
            }
        }
        return errors.isEmpty();
    }
}
