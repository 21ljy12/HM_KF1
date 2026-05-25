package com.campus.portal.controller;

import com.campus.portal.entity.Notice;
import com.campus.portal.repository.NoticeRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {
  private final NoticeRepository noticeRepository;

  public NoticeController(NoticeRepository noticeRepository) {
    this.noticeRepository = noticeRepository;
  }

  @GetMapping
  public List<Notice> list(@RequestParam(required = false) String campus) {
    if (campus == null || campus.isBlank()) {
      return noticeRepository.findAllByOrderByDateDesc();
    }
    return noticeRepository.findByCampusOrderByDateDesc(campus);
  }
}
