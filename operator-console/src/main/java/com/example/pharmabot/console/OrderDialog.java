package com.example.pharmabot.console;

import com.example.pharmabot.common.domain.PrescriptionOrder;
import com.example.pharmabot.common.service.FulfillmentService;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import javafx.collections.ObservableList;

public class OrderDialog {
  private final FulfillmentService service;
  private final ObservableList<PrescriptionOrder> backing;

  public OrderDialog(FulfillmentService service, ObservableList<PrescriptionOrder> backing) {
    this.service = service; this.backing = backing;
  }

  public void show(javafx.scene.control.Button owner) {
    var dialog = new Dialog<Void>();
    dialog.setTitle("Enter Customer Prescription");

    var grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
    var nameField = new TextField();
    var ndcField = new TextField();
    var qtyField = new TextField();
    var notesField = new TextArea();

    grid.addRow(0, new Label("Patient Name:"), nameField);
    grid.addRow(1, new Label("Drug NDC:"), ndcField);
    grid.addRow(2, new Label("Quantity:"), qtyField);
    grid.addRow(3, new Label("Notes:"), notesField);

    var submit = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(submit, ButtonType.CLOSE);
    dialog.getDialogPane().setContent(grid);

    var submitBtn = dialog.getDialogPane().lookupButton(submit);
    submitBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
      try {
        var order = new PrescriptionOrder(
          nameField.getText(), ndcField.getText(), Integer.parseInt(qtyField.getText()), notesField.getText()
        );
        service.addOrder(order);
        backing.setAll(service.getOrders());
      } catch (Exception ex) {
        e.consume();
        new Alert(Alert.AlertType.ERROR, "Invalid input: " + ex.getMessage()).showAndWait();
      }
    });

    dialog.show();
  }
}