package vn.iotstar.model;

public record ProductInput(Long productId, String productName, Integer quantity, Double unitPrice,
        String images, String description, Double discount, Integer status, Long categoryId) {
}
