package com.ecommerce.productservice.service;

import com.ecommerce.productservice.entity.Inventory;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.enums.ProductStatusEnum;
import com.ecommerce.productservice.exception.CategoryNotFoundException;
import com.ecommerce.productservice.exception.InventoryNotFoundException;
import com.ecommerce.productservice.exception.OutOfStockException;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.payload.InventoryRequest;
import com.ecommerce.productservice.payload.InventoryResponse;
import com.ecommerce.productservice.payload.ProductRequest;
import com.ecommerce.productservice.payload.ProductResponse;
import com.ecommerce.productservice.repository.InventoryRepository;
import com.ecommerce.productservice.repository.ProductCategoryRepository;
import com.ecommerce.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final InventoryRepository inventoryRepository;

    public ProductServiceImpl(ProductRepository productRepository, ProductCategoryRepository productCategoryRepository, InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    @Override
    public ProductResponse addProduct(ProductRequest productRequest) {
        ProductCategory category = productCategoryRepository
                .findById(productRequest.getCategoryId())
                .orElseThrow(() ->
                        new CategoryNotFoundException(
                                "Category not found with id : "
                                        + productRequest.getCategoryId()));

        Product product = Product.builder()
                .name(productRequest.getName())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .brand(productRequest.getBrand())
                .category(category)
                .status(ProductStatusEnum.ACTIVE)
                .build();

        Product savedProduct = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .quantity(productRequest.getQuantity())
                .reservedQuantity(0)
                .reorderLevel(10)
                .inStock(true)
                .build();

        Inventory savedInventory = inventoryRepository.save(inventory);

        return mapToResponse(savedProduct, savedInventory);
    }

    private ProductResponse mapToResponse(Product product,
                                          Inventory inventory) {

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .brand(product.getBrand())
                .categoryName(product.getCategory().getDisplayName())
                .status(product.getStatus())
                .quantity(inventory.getQuantity())
                .availableQuantity(inventory.getAvailableQuantity())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found with id : " + id));

        ProductCategory category = productCategoryRepository.findById(productRequest.getCategoryId())
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found with id : " + productRequest.getCategoryId()));

        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setBrand(productRequest.getBrand());
        product.setCategory(category);

        Product updatedProduct = productRepository.save(product);

        Inventory inventory = inventoryRepository.findByProduct(updatedProduct)
                .orElseThrow(() ->
                        new InventoryNotFoundException("Inventory not found"));

        inventory.setQuantity(productRequest.getQuantity());

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return mapToResponse(updatedProduct, updatedInventory);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found with id : " + id));

        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() ->
                        new InventoryNotFoundException("Inventory not found"));

        return mapToResponse(product, inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(product -> mapToResponse(product, product.getInventory()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String keyword) {

        return productRepository
                .findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(product -> mapToResponse(product, product.getInventory()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        ProductCategory category = productCategoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));

        return productRepository.findByCategory(category)
                .stream()
                .map(product -> mapToResponse(product, product.getInventory()))
                .toList();
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        product.setStatus(ProductStatusEnum.INACTIVE);

        productRepository.save(product);
    }

    @Override
    @Transactional
    public InventoryResponse updateInventory(Long productId,
                                             InventoryRequest inventoryRequest) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() ->
                        new InventoryNotFoundException("Inventory not found"));

        inventory.setQuantity(inventoryRequest.getQuantity());

        Inventory savedInventory = inventoryRepository.save(inventory);

        return InventoryResponse.builder()
                .productId(product.getId())
                .quantity(savedInventory.getQuantity())
                .reservedQuantity(savedInventory.getReservedQuantity())
                .availableQuantity(savedInventory.getAvailableQuantity())
                .inStock(savedInventory.getInStock())
                .build();
    }

    @Override
    @Transactional
    public InventoryResponse deductInventory(Long productId,
                                             InventoryRequest request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() ->
                        new InventoryNotFoundException("Inventory not found"));

        if (inventory.getAvailableQuantity() < request.getQuantity()) {
            throw new OutOfStockException("Insufficient inventory");
        }

        inventory.setQuantity(
                inventory.getQuantity() - request.getQuantity());

        Inventory savedInventory = inventoryRepository.save(inventory);

        return InventoryResponse.builder()
                .productId(product.getId())
                .quantity(savedInventory.getQuantity())
                .reservedQuantity(savedInventory.getReservedQuantity())
                .availableQuantity(savedInventory.getAvailableQuantity())
                .inStock(savedInventory.getInStock())
                .build();
    }

    @Override
    @Transactional
    public InventoryResponse restoreInventory(Long productId,
                                              InventoryRequest request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() ->
                        new InventoryNotFoundException("Inventory not found"));

        inventory.setQuantity(
                inventory.getQuantity() + request.getQuantity());

        Inventory savedInventory = inventoryRepository.save(inventory);

        return InventoryResponse.builder()
                .productId(product.getId())
                .quantity(savedInventory.getQuantity())
                .reservedQuantity(savedInventory.getReservedQuantity())
                .availableQuantity(savedInventory.getAvailableQuantity())
                .inStock(savedInventory.getInStock())
                .build();
    }
}
