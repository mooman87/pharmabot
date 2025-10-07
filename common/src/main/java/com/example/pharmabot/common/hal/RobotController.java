package com.example.pharmabot.common.hal;

import com.example.pharmabot.common.domain.PrescriptionOrder;
import com.example.pharmabot.common.domain.RobotState;
import java.util.function.Consumer;

public interface RobotController {
  RobotState getState();
  void setOnTelemetry(Consumer<String> listener);
  void setOnStateChange(Consumer<RobotState> listener);
  void enqueue(PrescriptionOrder order);
  void start();
  void pause();
  void resume();
  void emergencyStop();
  void clearFault();
}