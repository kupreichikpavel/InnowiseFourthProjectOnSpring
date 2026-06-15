package com.example.innowisefourthprojectonspring.repository;

import com.example.innowisefourthprojectonspring.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}