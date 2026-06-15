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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void showUserOrdersShouldReturnOrdersView() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", "password");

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

        when(orderService.findUserOrders("user")).thenReturn(List.of(order));

        mockMvc.perform(get("/orders").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("orders"))
                .andExpect(model().attributeExists("orders"));

        verify(orderService).findUserOrders("user");
    }

    @Test
    void createOrderShouldRedirectToOrders() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", "password");

        mockMvc.perform(post("/orders/create")
                        .principal(authentication)
                        .param("itemId", "10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        verify(orderService).createOrder(10L, "user");
    }

    @Test
    void cancelOrderShouldRedirectToOrders() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", "password");

        mockMvc.perform(post("/orders/1/cancel")
                        .principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        verify(orderService).cancelOwnOrder(1L, "user");
    }
}