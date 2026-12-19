package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.enums.ProductStatusEnum;
import com.ecommerce.productservice.payload.ProductRequest;
import com.ecommerce.productservice.payload.ProductResponse;
import com.ecommerce.productservice.security.JwtService;
import com.ecommerce.productservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

@WebMvcTest(ProductController.class)

public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private ProductService productService;

    @Test
    void testGetAllProducts() throws Exception {

        // Mock service response
        when(productService.getAllProducts())
                .thenReturn(Collections.emptyList());

        // Perform HTTP GET request
        mockMvc.perform(get("/api/products/getAll"))

                // Verify HTTP response
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        // Verify service method was called
        verify(productService).getAllProducts();
    }

    @Test
    void testAddProduct() throws Exception {

        // Prepare request JSON
        String requestJson = """
                {
                    "name": "Laptop",
                    "description": "Gaming Laptop",
                    "price": 75000.00,
                    "brand": "Dell",
                    "categoryId": 1,
                    "quantity": 20
                }
                """;
        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Laptop")
                .description("Gaming Laptop")
                .price(new BigDecimal("75000.00"))
                .brand("Dell")
                .categoryName("Electronics")
                .status(ProductStatusEnum.ACTIVE)
                .quantity(20)
                .availableQuantity(20)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productService.addProduct(any(ProductRequest.class)))
                .thenReturn(response);

        // Perform POST request
        mockMvc.perform(post("/api/products/add")
                .contentType(MediaType.APPLICATION_JSON)

                .content(requestJson))
                // Verify HTTP response
                .andExpect(status().isCreated())

                // Verify response JSON
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.description").value("Gaming Laptop"))
                .andExpect(jsonPath("$.price").value(75000.00))
                .andExpect(jsonPath("$.brand").value("Dell"))
                .andExpect(jsonPath("$.categoryName").value("Electronics"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.quantity").value(20))
                .andExpect(jsonPath("$.availableQuantity").value(20));

        // Verify service method
        verify(productService).addProduct(any(ProductRequest.class));
    }
}
