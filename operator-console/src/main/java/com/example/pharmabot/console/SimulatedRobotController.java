package com.example.pharmabot.console;

import com.example.pharmabot.common.domain.PrescriptionOrder;
import com.example.pharmabot.common.domain.RobotState;
import com.example.pharmabot.common.hal.RobotController;
import javafx.application.Platform;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Random;
import java.util.function.Consumer;

public class SimulatedRobotController implements RobotController {
  private RobotState state = RobotState.IDLE;
  private final Queue<PrescriptionOrder> q = new ArrayDeque<>();
  private Consumer<String> onTelemetry = s -> {};
  private Consumer<RobotState> onState = s -> {};
  private volatile boolean paused = false;
  private final Random rnd = new Random();

  @Override public RobotState getState() { return state; }
  @Override public void setOnTelemetry(Consumer<String> l){ this.onTelemetry = l; }
  @Override public void setOnStateChange(Consumer<RobotState> l){ this.onState = l; }
  private void setState(RobotState ns){ state = ns; Platform.runLater(() -> onState.accept(ns)); }

  @Override public void enqueue(PrescriptionOrder order){ q.add(order); log("Queued "+order.getId()+" for "+order.getPatientName()); }

  @Override public void start() { if (state==RobotState.E_STOP || state==RobotState.FAULT) return; new Thread(this::loop, "SimBot-Loop").start(); }

  private void loop() {
    while (!q.isEmpty()) {
      if (paused) { sleep(150); continue; }
      var order = q.peek();
      setState(RobotState.PICKING); log("Picking items for "+order.getId()); sleep(700 + rnd.nextInt(600));
      setState(RobotState.DISPENSING); log("Dispensing "+order.getQuantity()+" of "+order.getDrugNdc()); sleep(900 + rnd.nextInt(800));
      if (rnd.nextDouble() < 0.05) { setState(RobotState.FAULT); log("FAULT: Jam detected"); return; }
      setState(RobotState.VERIFYING); log("Verifying weight/barcode..."); sleep(600);
      order.setStatus(PrescriptionOrder.Status.READY);
      log("Order "+order.getId()+" ready.");
      q.remove();
      setState(q.isEmpty()? RobotState.IDLE : RobotState.PICKING);
      sleep(250);
    }
  }

  @Override public void pause(){ paused = true; setState(RobotState.PAUSED); log("Paused"); }
  @Override public void resume(){ paused = false; setState(RobotState.IDLE); log("Resumed"); }
  @Override public void emergencyStop(){ setState(RobotState.E_STOP); log("EMERGENCY STOP!"); }
  @Override public void clearFault(){ if (state==RobotState.FAULT){ setState(RobotState.IDLE); log("Fault cleared"); } }

  private void log(String s){ Platform.runLater(() -> onTelemetry.accept("["+state+"] "+s)); }
  private static void sleep(long ms){ try { Thread.sleep(ms); } catch (InterruptedException ignored) {} }
}