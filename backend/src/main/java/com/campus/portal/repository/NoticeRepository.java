package com.campus.portal.repository;

import com.campus.portal.entity.Notice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
  List<Notice> findByCampusOrderByDateDesc(String campus);

  List<Notice> findAllByOrderByDateDesc();
}
