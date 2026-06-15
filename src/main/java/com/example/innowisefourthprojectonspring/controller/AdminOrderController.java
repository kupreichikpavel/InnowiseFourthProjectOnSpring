package com.example.innowisefourthprojectonspring.controller;

import com.example.innowisefourthprojectonspring.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public String showAllOrders(Model model) {
        model.addAttribute("orders", orderService.findAllOrders());
        return "admin-orders";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id) {
        orderService.cancelOrderByAdmin(id);
        return "redirect:/admin/orders";
    }

    @PostMapping("/{id}/complete")
    public String completeOrder(@PathVariable Long id) {
        orderService.completeOrderByAdmin(id);
        return "redirect:/admin/orders";
    }
}