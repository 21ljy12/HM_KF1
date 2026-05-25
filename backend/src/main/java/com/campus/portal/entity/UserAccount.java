package com.campus.portal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class UserAccount {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 32)
  private String studentId;

  @Column(length = 20)
  private String phone;

  @Column(length = 120)
  private String email;

  @Column(nullable = false)
  private String passwordHash;

  protected UserAccount() {}

  public UserAccount(String studentId, String phone, String email, String passwordHash) {
    this.studentId = studentId;
    this.phone = phone;
    this.email = email;
    this.passwordHash = passwordHash;
  }

  public Long getId() {
    return id;
  }

  public String getStudentId() {
    return studentId;
  }

  public String getPhone() {
    return phone;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }
}
