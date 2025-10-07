package com.example.pharmabot.common.domain;

import java.time.Instant;
import java.util.UUID;

public class PrescriptionOrder {
  public enum Status { QUEUED, PICKING, DISPENSING, VERIFYING, READY, ERROR }

  private final String id;
  private String patientName;
  private String drugNdc;
  private int quantity;
  private Status status;
  private String notes;
  private final Instant createdAt;

  public PrescriptionOrder(String patientName, String drugNdc, int quantity, String notes) {
    this(UUID.randomUUID().toString(), patientName, drugNdc, quantity, Status.QUEUED, notes, Instant.now());
  }

  public PrescriptionOrder(String id, String patientName, String drugNdc, int quantity, Status status, String notes, Instant createdAt) {
    this.id = id;
    this.patientName = patientName;
    this.drugNdc = drugNdc;
    this.quantity = quantity;
    this.status = status;
    this.notes = notes;
    this.createdAt = createdAt;
  }

  public String getId() { return id; }
  public String getPatientName() { return patientName; }
  public String getDrugNdc() { return drugNdc; }
  public int getQuantity() { return quantity; }
  public Status getStatus() { return status; }
  public String getNotes() { return notes; }
  public Instant getCreatedAt() { return createdAt; }

  public void setStatus(Status s) { this.status = s; }
  public void setNotes(String n) { this.notes = n; }
}