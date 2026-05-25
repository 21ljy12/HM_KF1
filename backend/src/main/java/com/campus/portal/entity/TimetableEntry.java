package com.campus.portal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;

@Entity
public class TimetableEntry {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String studentId;
  private String className;
  @Column(name = "week_day")
  private String day;

  @Column(name = "course_time")
  private String time;
  private String course;
  private String room;
  private String teacher;

  protected TimetableEntry() {}

  public TimetableEntry(String studentId, String className, String day, String time, String course, String room, String teacher) {
    this.studentId = studentId;
    this.className = className;
    this.day = day;
    this.time = time;
    this.course = course;
    this.room = room;
    this.teacher = teacher;
  }

  public Long getId() {
    return id;
  }

  public String getStudentId() {
    return studentId;
  }

  public String getClassName() {
    return className;
  }

  public String getDay() {
    return day;
  }

  public String getTime() {
    return time;
  }

  public String getCourse() {
    return course;
  }

  public String getRoom() {
    return room;
  }

  public String getTeacher() {
    return teacher;
  }
}
