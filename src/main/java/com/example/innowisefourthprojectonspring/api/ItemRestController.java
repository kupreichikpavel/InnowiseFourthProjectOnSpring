package com.example.innowisefourthprojectonspring.api;

import com.example.innowisefourthprojectonspring.dto.ItemResponse;
import com.example.innowisefourthprojectonspring.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/items")
public class ItemRestController {

    private final ItemService itemService;

    @GetMapping
    public List<ItemResponse> findAll() {
        return itemService.findAll()
                .stream()
                .map(ItemResponse::from)
                .toList();
    }
}