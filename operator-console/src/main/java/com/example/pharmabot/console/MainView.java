package com.example.pharmabot.console;

import com.example.pharmabot.common.dao.OrderDao;
import com.example.pharmabot.common.domain.PrescriptionOrder;
import com.example.pharmabot.common.service.FulfillmentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class MainView {
  private final TextArea telemetry = new TextArea();
  private final Label stateLabel = new Label("State: IDLE");
  private final ObservableList<PrescriptionOrder> data = FXCollections.observableArrayList();
  private final TableView<PrescriptionOrder> table = new TableView<>(data);
  private final FulfillmentService svc;

  public MainView() {
    var robot = new SimulatedRobotController();
    var dao = new OrderDao();
    this.svc = new FulfillmentService(robot, dao);

    robot.setOnTelemetry(msg -> { telemetry.appendText(msg + "\n"); telemetry.setScrollTop(Double.MAX_VALUE); });
    robot.setOnStateChange(s -> stateLabel.setText("State: " + s.name()));

    setupTable();
  }

  public Pane getRoot() {
    var root = new BorderPane();
    root.setPadding(new Insets(10));

    var newOrderBtn = new Button("New Order");
    newOrderBtn.setOnAction(e -> new OrderDialog(svc, data).show((Button)e.getSource()));
    var addDemo = new Button("Add Demo Orders"); addDemo.setOnAction(e -> addDemoOrders());
    var start = new Button("Start"); start.setOnAction(e -> svc.start());
    var pause = new Button("Pause"); pause.setOnAction(e -> svc.pause());
    var resume = new Button("Resume"); resume.setOnAction(e -> svc.resume());
    var estop = new Button("E-Stop"); estop.setOnAction(e -> svc.eStop());
    var clearFault = new Button("Clear Fault"); clearFault.setOnAction(e -> svc.clearFault());

    var top = new HBox(10, newOrderBtn, addDemo, start, pause, resume, estop, clearFault, new Separator(), stateLabel);
    top.setPadding(new Insets(0,0,10,0));

    telemetry.setEditable(false); telemetry.setPrefRowCount(10);

    root.setTop(top);
    root.setCenter(table);
    root.setBottom(new VBox(new Label("Telemetry"), telemetry));
    return root;
  }

  private void setupTable() {
    var idCol = new TableColumn<PrescriptionOrder, String>("Order ID");
    idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));

    var patientCol = new TableColumn<PrescriptionOrder, String>("Patient");
    patientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientName()));

    var drugCol = new TableColumn<PrescriptionOrder, String>("Drug (NDC)");
    drugCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDrugNdc()));

    var qtyCol = new TableColumn<PrescriptionOrder, String>("Qty");
    qtyCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));

    var statusCol = new TableColumn<PrescriptionOrder, String>("Status");
    statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));

    table.getColumns().addAll(java.util.List.of(idCol, patientCol, drugCol, qtyCol, statusCol));
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
  }

  private void addDemoOrders() {
    var o1 = new PrescriptionOrder("Alex Morgan", "0002-8215-01", 30, "Once daily");
    var o2 = new PrescriptionOrder("Jamie Lee", "54868-1234-90", 90, "Mail order");
    var o3 = new PrescriptionOrder("Chris Park", "0009-5177-01", 14, "Refrigerated");
    svc.addOrder(o1); svc.addOrder(o2); svc.addOrder(o3);
    data.setAll(svc.getOrders());
  }
}