package com.example.innowisefourthprojectonspring.service;

import com.example.innowisefourthprojectonspring.dto.ItemRequest;
import com.example.innowisefourthprojectonspring.entity.Item;
import com.example.innowisefourthprojectonspring.exception.NotFoundException;
import com.example.innowisefourthprojectonspring.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    public List<Item> findAll() {
        log.debug("Finding all items");
        return itemRepository.findAll();
    }

    public Item findById(Long id) {
        log.debug("Finding item by id={}", id);

        return itemRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Item not found: id={}", id);
                    return new NotFoundException("Товар не найден: " + id);
                });
    }

    public Item save(ItemRequest request) {
        log.info("Creating new item: name={}, price={}", request.getName(), request.getPrice());

        Item item = Item.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .build();

        Item savedItem = itemRepository.save(item);

        log.info("Item created successfully: id={}, name={}",
                savedItem.getId(),
                savedItem.getName());

        return savedItem;
    }

    public Item update(Long id, ItemRequest request) {
        log.info("Updating item: id={}", id);

        Item item = findById(id);

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());

        Item updatedItem = itemRepository.save(item);

        log.info("Item updated successfully: id={}, name={}",
                updatedItem.getId(),
                updatedItem.getName());

        return updatedItem;
    }

    public void deleteById(Long id) {
        log.info("Deleting item: id={}", id);

        Item item = findById(id);
        itemRepository.delete(item);

        log.info("Item deleted successfully: id={}", id);
    }
}