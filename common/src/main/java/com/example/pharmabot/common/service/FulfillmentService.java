package com.example.pharmabot.common.service;

import com.example.pharmabot.common.dao.OrderDao;
import com.example.pharmabot.common.domain.PrescriptionOrder;
import com.example.pharmabot.common.hal.RobotController;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class FulfillmentService {
  private final RobotController robot;
  private final OrderDao dao;
  private final List<PrescriptionOrder> orders = new CopyOnWriteArrayList<>();

  public FulfillmentService(RobotController robot, OrderDao dao) {
    this.robot = robot; this.dao = dao;
  }

  public List<PrescriptionOrder> getOrders() { return orders; }

  public void addOrder(PrescriptionOrder o) {
    orders.add(o);
    dao.insert(o);
    robot.enqueue(o);
  }

  public void updateStatus(PrescriptionOrder o, PrescriptionOrder.Status s) {
    o.setStatus(s);
    dao.updateStatus(o.getId(), s);
  }

  public void start() { robot.start(); }
  public void pause() { robot.pause(); }
  public void resume() { robot.resume(); }
  public void eStop() { robot.emergencyStop(); }
  public void clearFault() { robot.clearFault(); }
}