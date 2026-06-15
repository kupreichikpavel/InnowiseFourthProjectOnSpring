package com.example.innowisefourthprojectonspring.controller;

import com.example.innowisefourthprojectonspring.entity.Item;
import com.example.innowisefourthprojectonspring.service.ItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
@AutoConfigureMockMvc(addFilters = false)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemService itemService;

    @Test
    void showItemsShouldReturnItemsView() throws Exception {
        Item item = Item.builder()
                .id(1L)
                .name("Laptop")
                .description("Good laptop")
                .price(new BigDecimal("1500.00"))
                .build();

        when(itemService.findAll()).thenReturn(List.of(item));

        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeExists("items"));

        verify(itemService).findAll();
    }

    @Test
    void showCreateFormShouldReturnItemFormView() throws Exception {
        mockMvc.perform(get("/items/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("item-form"))
                .andExpect(model().attributeExists("itemRequest"));
    }

    @Test
    void createItemShouldRedirectToItemsWhenDataIsValid() throws Exception {
        mockMvc.perform(post("/items")
                        .param("name", "Phone")
                        .param("description", "Good phone")
                        .param("price", "100.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));

        verify(itemService).save(any());
    }

    @Test
    void createItemShouldReturnFormWhenValidationFails() throws Exception {
        mockMvc.perform(post("/items")
                        .param("name", "")
                        .param("description", "Bad item")
                        .param("price", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("item-form"))
                .andExpect(model().attributeHasFieldErrors("itemRequest", "name", "price"));

        verify(itemService, never()).save(any());
    }

    @Test
    void showEditFormShouldReturnItemEditFormView() throws Exception {
        Item item = Item.builder()
                .id(1L)
                .name("Laptop")
                .description("Good laptop")
                .price(new BigDecimal("1500.00"))
                .build();

        when(itemService.findById(1L)).thenReturn(item);

        mockMvc.perform(get("/items/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("item-edit-form"))
                .andExpect(model().attributeExists("itemRequest"))
                .andExpect(model().attribute("itemId", 1L));

        verify(itemService).findById(1L);
    }

    @Test
    void updateItemShouldRedirectToItemsWhenDataIsValid() throws Exception {
        mockMvc.perform(post("/items/1/edit")
                        .param("name", "Updated laptop")
                        .param("description", "Updated description")
                        .param("price", "2000.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));

        verify(itemService).update(eq(1L), any());
    }

    @Test
    void updateItemShouldReturnEditFormWhenValidationFails() throws Exception {
        mockMvc.perform(post("/items/1/edit")
                        .param("name", "")
                        .param("description", "Updated description")
                        .param("price", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("item-edit-form"))
                .andExpect(model().attribute("itemId", 1L))
                .andExpect(model().attributeHasFieldErrors("itemRequest", "name", "price"));

        verify(itemService, never()).update(anyLong(), any());
    }

    @Test
    void deleteItemShouldRedirectToItems() throws Exception {
        mockMvc.perform(post("/items/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));

        verify(itemService).deleteById(1L);
    }
}