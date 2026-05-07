package com.smartshop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartshop.dto.ProductDTO;
import com.smartshop.security.JwtAuthenticationFilter;
import com.smartshop.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = ProductController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
@DisplayName("ProductController Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private ProductDTO testProductDTO;

    @BeforeEach
    void setUp() {
        testProductDTO = ProductDTO.builder()
                .id(1L)
                .name("Samsung 55\" QLED 4K")
                .description("TV QLED 4K")
                .price(new BigDecimal("1299.99"))
                .stock(15)
                .brand("Samsung")
                .categoryId(1L)
                .categoryName("Televisores")
                .rating(4.8)
                .reviewsCount(245)
                .featured(true)
                .build();
    }

    @Test
    @DisplayName("GET /api/products retorna lista de productos")
    @WithMockUser
    void getAll_ReturnsProductList() throws Exception {
        when(productService.findAll()).thenReturn(List.of(testProductDTO));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Samsung 55\" QLED 4K"))
                .andExpect(jsonPath("$[0].price").value(1299.99));
    }

    @Test
    @DisplayName("GET /api/products/featured retorna productos destacados")
    @WithMockUser
    void getFeatured_ReturnsFeaturedProducts() throws Exception {
        when(productService.findFeatured()).thenReturn(List.of(testProductDTO));

        mockMvc.perform(get("/api/products/featured"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].featured").value(true));
    }

    @Test
    @DisplayName("GET /api/products/{id} retorna producto por ID")
    @WithMockUser
    void getById_ReturnsProduct() throws Exception {
        when(productService.findById(1L)).thenReturn(testProductDTO);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Samsung 55\" QLED 4K"));
    }

    @Test
    @DisplayName("GET /api/products/search retorna resultados")
    @WithMockUser
    void search_ReturnsSearchResults() throws Exception {
        when(productService.search("samsung")).thenReturn(List.of(testProductDTO));

        mockMvc.perform(get("/api/products/search").param("q", "samsung"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand").value("Samsung"));
    }

    @Test
    @DisplayName("GET /api/products/category/{id} retorna productos de categoría")
    @WithMockUser
    void getByCategory_ReturnsCategoryProducts() throws Exception {
        when(productService.findByCategory(1L)).thenReturn(List.of(testProductDTO));

        mockMvc.perform(get("/api/products/category/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryId").value(1));
    }

    @Test
    @DisplayName("POST /api/products requiere rol ADMIN")
    @WithMockUser(roles = "USER")
    void create_WithUserRole_ReturnsForbidden() throws Exception {
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isForbidden());
    }
}
