package com.example.innowisefourthprojectonspring.controller;

import com.example.innowisefourthprojectonspring.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public String showUserOrders(Authentication authentication, Model model) {
        String userLogin = authentication.getName();

        model.addAttribute("orders", orderService.findUserOrders(userLogin));

        return "orders";
    }

    @PostMapping("/create")
    public String createOrder(@RequestParam Long itemId,
                              Authentication authentication) {

        String userLogin = authentication.getName();

        orderService.createOrder(itemId, userLogin);

        return "redirect:/orders";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                              Authentication authentication) {

        String userLogin = authentication.getName();

        orderService.cancelOwnOrder(id, userLogin);

        return "redirect:/orders";
    }
}