package com.campus.portal.controller;

import com.campus.portal.dto.ApiMessage;
import com.campus.portal.entity.LostItem;
import com.campus.portal.repository.LostItemRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/lost-item")
public class LostItemController {
  private final LostItemRepository lostItemRepository;
  private final Path uploadDir;

  public LostItemController(LostItemRepository lostItemRepository, @Value("${app.upload-dir}") String uploadDir) {
    this.lostItemRepository = lostItemRepository;
    this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
  }

  @GetMapping
  public List<LostItem> list() {
    return lostItemRepository.findAllByOrderByCreatedAtDesc();
  }

  @PostMapping
  public ResponseEntity<?> create(
      @RequestParam String title,
      @RequestParam String location,
      @RequestParam(required = false, defaultValue = "") String description,
      @RequestParam(required = false) MultipartFile image) throws IOException {
    if (title.isBlank() || location.isBlank()) {
      return ResponseEntity.badRequest().body(new ApiMessage("物品名称和发现地点不能为空"));
    }

    Files.createDirectories(uploadDir);
    String imageUrl = "";
    if (image != null && !image.isEmpty()) {
      String originalName = StringUtils.cleanPath(image.getOriginalFilename() == null ? "upload" : image.getOriginalFilename());
      String suffix = "";
      int dotIndex = originalName.lastIndexOf('.');
      if (dotIndex >= 0) {
        suffix = originalName.substring(dotIndex);
      }
      String fileName = UUID.randomUUID() + suffix;
      Files.copy(image.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
      imageUrl = "/uploads/" + fileName;
    }

    LostItem item = lostItemRepository.save(new LostItem(title, location, description, imageUrl));
    return ResponseEntity.status(HttpStatus.CREATED).body(item);
  }
}
