package com.campus.portal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Notice {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String campus;
  private String category;
  private String title;
  private String content;
  private LocalDate date;

  protected Notice() {}

  public Notice(String campus, String category, String title, String content, LocalDate date) {
    this.campus = campus;
    this.category = category;
    this.title = title;
    this.content = content;
    this.date = date;
  }

  public Long getId() {
    return id;
  }

  public String getCampus() {
    return campus;
  }

  public String getCategory() {
    return category;
  }

  public String getTitle() {
    return title;
  }

  public String getContent() {
    return content;
  }

  public LocalDate getDate() {
    return date;
  }
}
