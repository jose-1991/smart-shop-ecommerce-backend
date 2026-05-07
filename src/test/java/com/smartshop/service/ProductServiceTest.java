package com.smartshop.service;

import com.smartshop.dto.ProductDTO;
import com.smartshop.model.Category;
import com.smartshop.model.Product;
import com.smartshop.repository.CategoryRepository;
import com.smartshop.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Tests")
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category testCategory;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .id(1L).name("Televisores").description("TVs").build();

        testProduct = Product.builder()
                .id(1L)
                .name("Samsung 55\" QLED")
                .description("Smart TV 4K")
                .price(new BigDecimal("1299.99"))
                .stock(10)
                .brand("Samsung")
                .rating(4.8)
                .reviewsCount(245)
                .featured(true)
                .category(testCategory)
                .build();
    }

    @Test
    @DisplayName("findAll retorna lista de productos como DTO")
    void findAll_ReturnsProductDTOList() {
        when(productRepository.findAll()).thenReturn(List.of(testProduct));

        List<ProductDTO> result = productService.findAll();

        assertEquals(1, result.size());
        assertEquals("Samsung 55\" QLED", result.get(0).getName());
        assertEquals(new BigDecimal("1299.99"), result.get(0).getPrice());
        assertEquals("Televisores", result.get(0).getCategoryName());
    }

    @Test
    @DisplayName("findById con ID válido retorna ProductDTO")
    void findById_WithValidId_ReturnsProductDTO() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        ProductDTO result = productService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Samsung 55\" QLED", result.getName());
    }

    @Test
    @DisplayName("findById con ID inválido lanza excepción")
    void findById_WithInvalidId_ThrowsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.findById(99L));
    }

    @Test
    @DisplayName("findFeatured retorna solo productos destacados")
    void findFeatured_ReturnsOnlyFeaturedProducts() {
        when(productRepository.findByFeaturedTrue()).thenReturn(List.of(testProduct));

        List<ProductDTO> result = productService.findFeatured();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getFeatured());
    }

    @Test
    @DisplayName("findByCategory retorna productos de la categoría")
    void findByCategory_ReturnsCategoryProducts() {
        when(productRepository.findByCategoryId(1L)).thenReturn(List.of(testProduct));

        List<ProductDTO> result = productService.findByCategory(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getCategoryId());
    }

    @Test
    @DisplayName("search retorna productos que coinciden")
    void search_ReturnsMatchingProducts() {
        when(productRepository.searchProducts("samsung")).thenReturn(List.of(testProduct));

        List<ProductDTO> result = productService.search("samsung");

        assertEquals(1, result.size());
        assertTrue(result.get(0).getName().toLowerCase().contains("samsung") ||
                   result.get(0).getBrand().equalsIgnoreCase("Samsung"));
    }

    @Test
    @DisplayName("save crea producto y retorna DTO")
    void save_CreatesProductAndReturnsDTO() {
        ProductDTO dto = ProductDTO.builder()
                .name("Nuevo TV")
                .description("TV de prueba")
                .price(new BigDecimal("999.99"))
                .stock(5)
                .brand("LG")
                .categoryId(1L)
                .featured(false)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        ProductDTO result = productService.save(dto);

        assertNotNull(result);
        verify(productRepository).save(any(Product.class));
    }
}
