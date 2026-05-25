package com.campus.portal.controller;

import com.campus.portal.entity.TimetableEntry;
import com.campus.portal.repository.TimetableRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/timetable")
public class TimetableController {
  private final TimetableRepository timetableRepository;

  public TimetableController(TimetableRepository timetableRepository) {
    this.timetableRepository = timetableRepository;
  }

  @GetMapping
  public List<TimetableEntry> list(
      @RequestParam(required = false) String studentId,
      @RequestParam(required = false) String className) {
    if (studentId != null && !studentId.isBlank()) {
      return timetableRepository.findByStudentIdOrderByIdAsc(studentId);
    }
    if (className != null && !className.isBlank()) {
      return timetableRepository.findByClassNameOrderByIdAsc(className);
    }
    return timetableRepository.findAll();
  }
}
