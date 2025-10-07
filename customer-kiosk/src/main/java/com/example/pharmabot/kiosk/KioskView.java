package com.example.pharmabot.kiosk;

import com.example.pharmabot.common.dao.OrderDao;
import com.example.pharmabot.common.domain.PrescriptionOrder;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class KioskView {
  private final OrderDao dao = new OrderDao();
  private final ObservableList<PrescriptionOrder> results = FXCollections.observableArrayList();

  public Parent getRoot() {
    var root = new BorderPane(); root.setPadding(new Insets(16));

    var nameField = new TextField(); nameField.setPromptText("Patient Name");
    var ndcField = new TextField(); ndcField.setPromptText("Drug NDC");
    var qtyField = new TextField(); qtyField.setPromptText("Quantity");
    var notesField = new TextArea(); notesField.setPromptText("Notes (optional)");

    var submit = new Button("Submit Order");
    submit.setOnAction(e -> {
      try {
        var order = new PrescriptionOrder(nameField.getText(), ndcField.getText(), Integer.parseInt(qtyField.getText()), notesField.getText());
        dao.insert(order);
        new Alert(Alert.AlertType.INFORMATION, "Order submitted. ID: " + order.getId()).showAndWait();
        nameField.clear(); ndcField.clear(); qtyField.clear(); notesField.clear();
      } catch (Exception ex) {
        new Alert(Alert.AlertType.ERROR, "Invalid input: " + ex.getMessage()).showAndWait();
      }
    });

    var form = new VBox(8, new Label("Enter Prescription"), nameField, ndcField, qtyField, notesField, submit);
    form.setPadding(new Insets(0,0,12,0));

    var searchField = new TextField(); searchField.setPromptText("Search by patient name...");
    var searchBtn = new Button("Search");
    var table = new TableView<PrescriptionOrder>(results);

    var idCol = new TableColumn<PrescriptionOrder, String>("Order ID");
    idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getId()));
    var patientCol = new TableColumn<PrescriptionOrder, String>("Patient");
    patientCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPatientName()));
    var statusCol = new TableColumn<PrescriptionOrder, String>("Status");
    statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus().name()));

    table.getColumns().addAll(java.util.List.of(idCol, patientCol, statusCol));
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    searchBtn.setOnAction(e -> results.setAll(dao.findByPatient(searchField.getText())));

    var lookup = new VBox(8, new Label("Lookup Existing Orders"), new HBox(8, searchField, searchBtn), table);

    root.setTop(form);
    root.setCenter(lookup);
    return root;
  }
}