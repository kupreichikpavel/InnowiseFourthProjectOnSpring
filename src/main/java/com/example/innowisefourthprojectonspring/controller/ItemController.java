package com.example.innowisefourthprojectonspring.controller;

import com.example.innowisefourthprojectonspring.dto.ItemRequest;
import com.example.innowisefourthprojectonspring.entity.Item;
import com.example.innowisefourthprojectonspring.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public String showItems(Model model) {
        model.addAttribute("items", itemService.findAll());
        return "items";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("itemRequest", new ItemRequest());
        return "item-form";
    }

    @PostMapping
    public String createItem(@Valid @ModelAttribute("itemRequest") ItemRequest itemRequest,
                             BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "item-form";
        }

        itemService.save(itemRequest);
        return "redirect:/items";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Item item = itemService.findById(id);

        model.addAttribute("itemId", id);
        model.addAttribute("itemRequest", ItemRequest.from(item));

        return "item-edit-form";
    }

    @PostMapping("/{id}/edit")
    public String updateItem(@PathVariable Long id,
                             @Valid @ModelAttribute("itemRequest") ItemRequest itemRequest,
                             BindingResult bindingResult,
                             Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("itemId", id);
            return "item-edit-form";
        }

        itemService.update(id, itemRequest);
        return "redirect:/items";
    }

    @PostMapping("/{id}/delete")
    public String deleteItem(@PathVariable Long id) {
        itemService.deleteById(id);
        return "redirect:/items";
    }
}