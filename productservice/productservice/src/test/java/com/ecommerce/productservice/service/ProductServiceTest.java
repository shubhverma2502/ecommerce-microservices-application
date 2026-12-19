package com.ecommerce.productservice.service;

import com.ecommerce.productservice.entity.Inventory;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.enums.ProductStatusEnum;
import com.ecommerce.productservice.exception.OutOfStockException;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.payload.InventoryRequest;
import com.ecommerce.productservice.payload.ProductResponse;
import com.ecommerce.productservice.repository.InventoryRepository;
import com.ecommerce.productservice.repository.ProductCategoryRepository;
import com.ecommerce.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductCategoryRepository categoryRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void testGetProductSuccess() {

        Product product = mock(Product.class);
        ProductCategory category = mock(ProductCategory.class);
        Inventory inventory = mock(Inventory.class);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(inventoryRepository.findByProduct(product))
                .thenReturn(Optional.of(inventory));

        when(product.getCategory()).thenReturn(category);
        when(product.getName()).thenReturn("Laptop");
        when(category.getDisplayName()).thenReturn("Electronics");
        when(inventory.getQuantity()).thenReturn(20);
        when(inventory.getAvailableQuantity()).thenReturn(18);

        ProductResponse response = productService.getProduct(1L);

        assertNotNull(response);
        assertEquals("Laptop", response.getName());
        assertEquals("Electronics", response.getCategoryName());
        assertEquals(20, response.getQuantity());
        assertEquals(18, response.getAvailableQuantity());

        verify(productRepository).findById(1L);
        verify(inventoryRepository).findByProduct(product);
    }

    @Test
    void testGetProductNotFound() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.getProduct(1L));

        verify(productRepository).findById(1L);

        verifyNoInteractions(inventoryRepository);
    }


    // 3. Test inventory not found

    @Test
    void testInventoryNotFound() {

        Product product = mock(Product.class);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(inventoryRepository.findByProduct(product))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> productService.getProduct(1L));
    }


    // 4. Test deduct inventory when stock is insufficient

    @Test
    void testDeductInventoryOutOfStock() {

        Product product = mock(Product.class);
        Inventory inventory = mock(Inventory.class);
        InventoryRequest request = mock(InventoryRequest.class);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(inventoryRepository.findByProduct(product))
                .thenReturn(Optional.of(inventory));

        when(inventory.getAvailableQuantity()).thenReturn(3);
        when(request.getQuantity()).thenReturn(5);

        assertThrows(OutOfStockException.class,
                () -> productService.deductInventory(1L, request));

        verify(inventoryRepository, never()).save(any());

    }


    // 5. Test delete product (soft delete)

    @Test
    void testDeleteProduct() {

        Product product = mock(Product.class);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(product).setStatus(ProductStatusEnum.INACTIVE);

        verify(productRepository).save(product);
    }

}
