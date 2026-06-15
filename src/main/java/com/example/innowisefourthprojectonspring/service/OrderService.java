package com.example.innowisefourthprojectonspring.service;

import com.example.innowisefourthprojectonspring.entity.Item;
import com.example.innowisefourthprojectonspring.entity.Order;
import com.example.innowisefourthprojectonspring.entity.OrderStatus;
import com.example.innowisefourthprojectonspring.entity.User;
import com.example.innowisefourthprojectonspring.exception.NotFoundException;
import com.example.innowisefourthprojectonspring.repository.ItemRepository;
import com.example.innowisefourthprojectonspring.repository.OrderRepository;
import com.example.innowisefourthprojectonspring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Transactional
    public Order createOrder(Long itemId, String userLogin) {
        log.info("Creating order: itemId={}, userLogin={}", itemId, userLogin);

        User user = userRepository.findByLogin(userLogin)
                .orElseThrow(() -> {
                    log.warn("User not found while creating order: login={}", userLogin);
                    return new NotFoundException("Пользователь не найден: " + userLogin);
                });

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> {
                    log.warn("Item not found while creating order: itemId={}", itemId);
                    return new NotFoundException("Товар не найден: " + itemId);
                });

        Order order = Order.builder()
                .user(user)
                .item(item)
                .status(OrderStatus.CREATED)
                .build();

        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully: orderId={}, userLogin={}, itemId={}",
                savedOrder.getId(),
                userLogin,
                itemId);

        return savedOrder;
    }

    public List<Order> findUserOrders(String userLogin) {
        log.debug("Finding orders for userLogin={}", userLogin);
        return orderRepository.findByUserLoginOrderByCreatedAtDesc(userLogin);
    }

    @Transactional
    public void cancelOwnOrder(Long orderId, String userLogin) {
        log.info("User tries to cancel own order: orderId={}, userLogin={}", orderId, userLogin);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    log.warn("Order not found while user cancel: orderId={}", orderId);
                    return new NotFoundException("Заказ не найден: " + orderId);
                });

        if (!order.getUser().getLogin().equals(userLogin)) {
            log.warn("User tried to cancel foreign order: orderId={}, userLogin={}, ownerLogin={}",
                    orderId,
                    userLogin,
                    order.getUser().getLogin());

            throw new IllegalStateException("Нельзя отменить чужой заказ");
        }

        if (order.getStatus() != OrderStatus.CREATED) {
            log.warn("User tried to cancel order with invalid status: orderId={}, status={}",
                    orderId,
                    order.getStatus());

            throw new IllegalStateException("Можно отменить только заказ в статусе CREATED");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        log.info("Order cancelled by user: orderId={}, userLogin={}", orderId, userLogin);
    }

    public List<Order> findAllOrders() {
        log.debug("Finding all orders for admin");
        return orderRepository.findAllOrdersOrderByCreatedAtDesc();
    }

    @Transactional
    public void cancelOrderByAdmin(Long orderId) {
        log.info("Admin tries to cancel order: orderId={}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    log.warn("Order not found while admin cancel: orderId={}", orderId);
                    return new NotFoundException("Заказ не найден: " + orderId);
                });

        if (order.getStatus() == OrderStatus.COMPLETED) {
            log.warn("Admin tried to cancel completed order: orderId={}", orderId);
            throw new IllegalStateException("Нельзя отменить завершённый заказ");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        log.info("Order cancelled by admin: orderId={}", orderId);
    }

    @Transactional
    public void completeOrderByAdmin(Long orderId) {
        log.info("Admin tries to complete order: orderId={}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    log.warn("Order not found while admin complete: orderId={}", orderId);
                    return new NotFoundException("Заказ не найден: " + orderId);
                });

        if (order.getStatus() == OrderStatus.CANCELLED) {
            log.warn("Admin tried to complete cancelled order: orderId={}", orderId);
            throw new IllegalStateException("Нельзя завершить отменённый заказ");
        }

        order.setStatus(OrderStatus.COMPLETED);
        orderRepository.save(order);

        log.info("Order completed by admin: orderId={}", orderId);
    }
}