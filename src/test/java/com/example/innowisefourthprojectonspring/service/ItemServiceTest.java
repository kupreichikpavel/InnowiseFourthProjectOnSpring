package com.example.innowisefourthprojectonspring.service;

import com.example.innowisefourthprojectonspring.dto.ItemRequest;
import com.example.innowisefourthprojectonspring.entity.Item;
import com.example.innowisefourthprojectonspring.exception.NotFoundException;
import com.example.innowisefourthprojectonspring.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemService itemService;

    @Test
    void findAllShouldReturnItems() {
        Item item = Item.builder()
                .id(1L)
                .name("Phone")
                .description("Good phone")
                .price(new BigDecimal("100.00"))
                .build();

        when(itemRepository.findAll()).thenReturn(List.of(item));

        List<Item> result = itemService.findAll();

        assertEquals(1, result.size());
        assertEquals("Phone", result.get(0).getName());

        verify(itemRepository).findAll();
    }

    @Test
    void findByIdShouldReturnItemWhenItemExists() {
        Item item = Item.builder()
                .id(1L)
                .name("Phone")
                .description("Good phone")
                .price(new BigDecimal("100.00"))
                .build();

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        Item result = itemService.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Phone", result.getName());

        verify(itemRepository).findById(1L);
    }

    @Test
    void findByIdShouldThrowExceptionWhenItemDoesNotExist() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> itemService.findById(99L)
        );

        assertEquals("Товар не найден: 99", exception.getMessage());

        verify(itemRepository).findById(99L);
    }

    @Test
    void saveShouldCreateNewItem() {
        ItemRequest request = new ItemRequest();
        request.setName("Laptop");
        request.setDescription("Gaming laptop");
        request.setPrice(new BigDecimal("1500.00"));

        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> {
            Item item = invocation.getArgument(0);
            item.setId(1L);
            return item;
        });

        Item result = itemService.save(request);

        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
        assertEquals("Gaming laptop", result.getDescription());
        assertEquals(new BigDecimal("1500.00"), result.getPrice());

        ArgumentCaptor<Item> itemCaptor = ArgumentCaptor.forClass(Item.class);
        verify(itemRepository).save(itemCaptor.capture());

        Item savedItem = itemCaptor.getValue();

        assertEquals("Laptop", savedItem.getName());
        assertEquals("Gaming laptop", savedItem.getDescription());
        assertEquals(new BigDecimal("1500.00"), savedItem.getPrice());
    }

    @Test
    void updateShouldUpdateExistingItem() {
        Item existingItem = Item.builder()
                .id(1L)
                .name("Old name")
                .description("Old description")
                .price(new BigDecimal("100.00"))
                .build();

        ItemRequest request = new ItemRequest();
        request.setName("New name");
        request.setDescription("New description");
        request.setPrice(new BigDecimal("200.00"));

        when(itemRepository.findById(1L)).thenReturn(Optional.of(existingItem));
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Item result = itemService.update(1L, request);

        assertEquals(1L, result.getId());
        assertEquals("New name", result.getName());
        assertEquals("New description", result.getDescription());
        assertEquals(new BigDecimal("200.00"), result.getPrice());

        verify(itemRepository).findById(1L);
        verify(itemRepository).save(existingItem);
    }

    @Test
    void deleteByIdShouldDeleteExistingItem() {
        Item item = Item.builder()
                .id(1L)
                .name("Phone")
                .description("Good phone")
                .price(new BigDecimal("100.00"))
                .build();

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        itemService.deleteById(1L);

        verify(itemRepository).findById(1L);
        verify(itemRepository).delete(item);
    }
}