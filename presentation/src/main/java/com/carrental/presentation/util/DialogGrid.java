package com.carrental.presentation.util;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/**
 * Helper to build a two-column form GridPane that won't collapse the label
 * column to "..." regardless of CSS. Column 0 is a fixed-width label column
 * (right-aligned), column 1 grows to fill the remaining dialog width.
 */
public final class DialogGrid {

    private DialogGrid() {}

    public static GridPane create() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 24, 12, 24));

        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(150);
        labelCol.setPrefWidth(150);
        labelCol.setHalignment(HPos.LEFT);

        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        fieldCol.setFillWidth(true);
        fieldCol.setMinWidth(220);

        grid.getColumnConstraints().addAll(labelCol, fieldCol);
        return grid;
    }
}
