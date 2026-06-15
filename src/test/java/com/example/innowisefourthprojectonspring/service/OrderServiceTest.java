package com.example.innowisefourthprojectonspring.service;

import com.example.innowisefourthprojectonspring.entity.*;
import com.example.innowisefourthprojectonspring.exception.NotFoundException;
import com.example.innowisefourthprojectonspring.repository.ItemRepository;
import com.example.innowisefourthprojectonspring.repository.OrderRepository;
import com.example.innowisefourthprojectonspring.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private User otherUser;
    private Item item;
    private Order order;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .login("user")
                .name("User")
                .password("hash")
                .role(Role.USER)
                .build();

        otherUser = User.builder()
                .id(2L)
                .login("other")
                .name("Other")
                .password("hash")
                .role(Role.USER)
                .build();

        item = Item.builder()
                .id(10L)
                .name("Laptop")
                .description("Good laptop")
                .price(new BigDecimal("1500.00"))
                .build();

        order = Order.builder()
                .id(100L)
                .user(user)
                .item(item)
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createOrderShouldSaveOrder() {
        when(userRepository.findByLogin("user")).thenReturn(Optional.of(user));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(100L);
            return savedOrder;
        });

        Order result = orderService.createOrder(10L, "user");

        assertEquals(100L, result.getId());
        assertEquals(user, result.getUser());
        assertEquals(item, result.getItem());
        assertEquals(OrderStatus.CREATED, result.getStatus());

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();

        assertEquals(user, savedOrder.getUser());
        assertEquals(item, savedOrder.getItem());
        assertEquals(OrderStatus.CREATED, savedOrder.getStatus());
    }

    @Test
    void createOrderShouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findByLogin("unknown")).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> orderService.createOrder(10L, "unknown")
        );

        assertEquals("Пользователь не найден: unknown", exception.getMessage());

        verify(userRepository).findByLogin("unknown");
        verify(itemRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrderShouldThrowExceptionWhenItemDoesNotExist() {
        when(userRepository.findByLogin("user")).thenReturn(Optional.of(user));
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> orderService.createOrder(10L, "user")
        );

        assertEquals("Товар не найден: 10", exception.getMessage());

        verify(userRepository).findByLogin("user");
        verify(itemRepository).findById(10L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void findUserOrdersShouldReturnUserOrders() {
        when(orderRepository.findByUserLoginOrderByCreatedAtDesc("user"))
                .thenReturn(List.of(order));

        List<Order> result = orderService.findUserOrders("user");

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getId());

        verify(orderRepository).findByUserLoginOrderByCreatedAtDesc("user");
    }

    @Test
    void cancelOwnOrderShouldCancelCreatedOrder() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        orderService.cancelOwnOrder(100L, "user");

        assertEquals(OrderStatus.CANCELLED, order.getStatus());

        verify(orderRepository).findById(100L);
        verify(orderRepository).save(order);
    }

    @Test
    void cancelOwnOrderShouldThrowExceptionWhenOrderBelongsToAnotherUser() {
        order.setUser(otherUser);

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOwnOrder(100L, "user")
        );

        assertEquals("Нельзя отменить чужой заказ", exception.getMessage());

        verify(orderRepository).findById(100L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancelOwnOrderShouldThrowExceptionWhenOrderIsNotCreated() {
        order.setStatus(OrderStatus.COMPLETED);

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOwnOrder(100L, "user")
        );

        assertEquals("Можно отменить только заказ в статусе CREATED", exception.getMessage());

        verify(orderRepository).findById(100L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void findAllOrdersShouldReturnAllOrders() {
        when(orderRepository.findAllOrdersOrderByCreatedAtDesc())
                .thenReturn(List.of(order));

        List<Order> result = orderService.findAllOrders();

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getId());

        verify(orderRepository).findAllOrdersOrderByCreatedAtDesc();
    }

    @Test
    void cancelOrderByAdminShouldCancelOrder() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        orderService.cancelOrderByAdmin(100L);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());

        verify(orderRepository).findById(100L);
        verify(orderRepository).save(order);
    }

    @Test
    void cancelOrderByAdminShouldThrowExceptionWhenOrderIsCompleted() {
        order.setStatus(OrderStatus.COMPLETED);

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOrderByAdmin(100L)
        );

        assertEquals("Нельзя отменить завершённый заказ", exception.getMessage());

        verify(orderRepository).findById(100L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void completeOrderByAdminShouldCompleteOrder() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        orderService.completeOrderByAdmin(100L);

        assertEquals(OrderStatus.COMPLETED, order.getStatus());

        verify(orderRepository).findById(100L);
        verify(orderRepository).save(order);
    }

    @Test
    void completeOrderByAdminShouldThrowExceptionWhenOrderIsCancelled() {
        order.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderService.completeOrderByAdmin(100L)
        );

        assertEquals("Нельзя завершить отменённый заказ", exception.getMessage());

        verify(orderRepository).findById(100L);
        verify(orderRepository, never()).save(any());
    }
}