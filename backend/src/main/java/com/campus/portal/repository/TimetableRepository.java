package com.campus.portal.repository;

import com.campus.portal.entity.TimetableEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimetableRepository extends JpaRepository<TimetableEntry, Long> {
  List<TimetableEntry> findByStudentIdOrderByIdAsc(String studentId);

  List<TimetableEntry> findByClassNameOrderByIdAsc(String className);
}
