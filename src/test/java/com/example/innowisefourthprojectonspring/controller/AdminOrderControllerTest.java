package com.example.innowisefourthprojectonspring.controller;

import com.example.innowisefourthprojectonspring.entity.Item;
import com.example.innowisefourthprojectonspring.entity.Order;
import com.example.innowisefourthprojectonspring.entity.OrderStatus;
import com.example.innowisefourthprojectonspring.entity.Role;
import com.example.innowisefourthprojectonspring.entity.User;
import com.example.innowisefourthprojectonspring.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminOrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void showAllOrdersShouldReturnAdminOrdersView() throws Exception {
        User user = User.builder()
                .id(1L)
                .login("user")
                .name("User")
                .password("hash")
                .role(Role.USER)
                .build();

        Item item = Item.builder()
                .id(1L)
                .name("Laptop")
                .description("Good laptop")
                .price(new BigDecimal("1500.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .user(user)
                .item(item)
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.findAllOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-orders"))
                .andExpect(model().attributeExists("orders"));

        verify(orderService).findAllOrders();
    }

    @Test
    void cancelOrderShouldRedirectToAdminOrders() throws Exception {
        mockMvc.perform(post("/admin/orders/1/cancel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));

        verify(orderService).cancelOrderByAdmin(1L);
    }

    @Test
    void completeOrderShouldRedirectToAdminOrders() throws Exception {
        mockMvc.perform(post("/admin/orders/1/complete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));

        verify(orderService).completeOrderByAdmin(1L);
    }
}