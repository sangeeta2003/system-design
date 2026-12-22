package com.example.redis.service;

import com.example.redis.entity.Product;
import com.example.redis.repository.ProductRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StringRedisTemplate redisTemplate;

    public ProductService(ProductRepository productRepository,
                          StringRedisTemplate redisTemplate) {
        this.productRepository = productRepository;
        this.redisTemplate = redisTemplate;
    }

    // Save product in MySQL
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // Get product from Redis or MySQL
    public Product getProduct(Long id) {

        String key = "product:" + id;

        // Step 1: Check Redis
        String cachedData = redisTemplate.opsForValue().get(key);

        if (cachedData != null) {

            System.out.println("CACHE HIT - Data from Redis");

            // Convert stored string into Product
            String[] data = cachedData.split("\\|", -1);

            Product product = new Product();
            product.setId(Long.parseLong(data[0]));
            product.setName(data[1]);
            product.setPrice(Double.parseDouble(data[2]));

            return product;
        }

        // Step 2: Cache miss, fetch from MySQL
        System.out.println("CACHE MISS - Data from MySQL");

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        // Step 3: Convert Product into a simple string
        String value = product.getId() + "|"
                + product.getName() + "|"
                + product.getPrice();

        // Step 4: Save in Redis for 10 minutes
        redisTemplate.opsForValue()
                .set(key, value, Duration.ofMinutes(10));

        return product;
    }

    // Update product
    public Product updateProduct(Long id, Product updatedProduct) {

        Product existing = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        existing.setName(updatedProduct.getName());
        existing.setPrice(updatedProduct.getPrice());

        Product saved = productRepository.save(existing);

        // Remove old cached data
        redisTemplate.delete("product:" + id);

        return saved;
    }

    // Delete product
    public void deleteProduct(Long id) {

        productRepository.deleteById(id);

        redisTemplate.delete("product:" + id);
    }
}