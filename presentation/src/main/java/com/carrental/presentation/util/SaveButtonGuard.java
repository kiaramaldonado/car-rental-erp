package com.carrental.presentation.util;

import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;

import java.util.List;
import java.util.function.Supplier;

/**
 * Wires a dialog's "Save" button so it blocks the dialog from closing when the
 * provided validator returns errors. The errors are shown to the user as a
 * single red alert. Cleaner than duplicating the event filter setup in every
 * controller.
 */
public final class SaveButtonGuard {

    private SaveButtonGuard() {}

    /**
     * @param dialog        the Dialog instance
     * @param saveBtn       the ButtonType used for the "Save" button
     * @param validator     supplies the list of errors; empty list = OK
     */
    public static void install(Dialog<?> dialog, ButtonType saveBtn,
                                Supplier<List<String>> validator) {
        Button btn = (Button) dialog.getDialogPane().lookupButton(saveBtn);
        if (btn == null) return;
        btn.addEventFilter(ActionEvent.ACTION, ev -> {
            List<String> errors = validator.get();
            if (errors != null && !errors.isEmpty()) {
                ev.consume();
                AlertHelper.showError("Revisa el formulario",
                        "• " + String.join("\n• ", errors));
            }
        });
    }
}
