package com.ecommerce.productservice.integration;

import com.ecommerce.productservice.ProductServiceApplication;
import com.ecommerce.productservice.entity.Inventory;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.enums.ProductCategoryTypeEnum;
import com.ecommerce.productservice.repository.InventoryRepository;
import com.ecommerce.productservice.repository.ProductCategoryRepository;
import com.ecommerce.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ProductServiceApplication.class)
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCategoryRepository categoryRepository;

    @Autowired
    private InventoryRepository inventoryRepository;


    @Test
    void testGetAllProducts() throws Exception {
        mockMvc.perform(get("/api/products/getAll"))
                .andExpect(status().isOk());
    }

    @Test
    void testAddProductIntegration() throws Exception {

        // 1. Create and save a category
        ProductCategory category = categoryRepository
                .findByCategoryName(ProductCategoryTypeEnum.ELECTRONICS)
                .orElseGet(() -> categoryRepository.save(
                        ProductCategory.builder()
                                .categoryName(ProductCategoryTypeEnum.ELECTRONICS)
                                .displayName("Electronics")
                                .active(true)
                                .build()
                ));

        category = categoryRepository.save(category);

        // 2. Prepare request JSON
        String requestJson = """
                {
                    "name": "Laptop",
                    "description": "Gaming Laptop",
                    "price": 75000.00,
                    "brand": "Dell",
                    "categoryId": %d,
                    "quantity": 20
                }
                """.formatted(category.getId());

        // 3. Call actual REST API
        mockMvc.perform(post("/api/products/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.brand").value("Dell"))
                .andExpect(jsonPath("$.quantity").value(20))
                .andExpect(jsonPath("$.availableQuantity").value(20));

        // 4. Verify product was saved in database
        assertEquals(1, productRepository.count());

        Product savedProduct = productRepository.findAll()
                .get(0);

        assertEquals("Laptop", savedProduct.getName());
        assertEquals("Dell", savedProduct.getBrand());
        assertEquals(category.getId(),
                savedProduct.getCategory().getId());

        // 5. Verify inventory was saved
        assertEquals(1, inventoryRepository.count());

        Inventory savedInventory = inventoryRepository.findAll()
                .get(0);

        assertEquals(20, savedInventory.getQuantity());
        assertEquals(20, savedInventory.getAvailableQuantity());
        assertEquals(0, savedInventory.getReservedQuantity());
        assertTrue(savedInventory.getInStock());

        assertEquals(savedProduct.getId(),
                savedInventory.getProduct().getId());
    }
}
