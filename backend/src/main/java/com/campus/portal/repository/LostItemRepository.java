package com.campus.portal.repository;

import com.campus.portal.entity.LostItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LostItemRepository extends JpaRepository<LostItem, Long> {
  List<LostItem> findAllByOrderByCreatedAtDesc();
}
