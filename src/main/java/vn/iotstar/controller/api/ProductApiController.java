package vn.iotstar.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import vn.iotstar.model.ProductInput;
import vn.iotstar.model.Response;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.StorageService;

@Tag(name = "Product API")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductApiController {
    private final ProductService productService;
    private final StorageService storage;

    @GetMapping
    public ResponseEntity<Response> getAll() {
        return ResponseEntity.ok(Response.ok("Thành công", productService.findAll()));
    }

    /** Tất cả sản phẩm, giá từ thấp đến cao (trang home) */
    @GetMapping("/sorted")
    public ResponseEntity<Response> sortedByPrice() {
        return ResponseEntity.ok(Response.ok("Thành công", productService.findAllByPriceAsc()));
    }

    /** Sản phẩm của 1 category (trang home) */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Response> byCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(Response.ok("Thành công", productService.findByCategory(categoryId)));
    }

    @GetMapping("/search")
    public ResponseEntity<Response> search(@RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(Response.ok("Thành công", productService.search(keyword, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(Response.ok("Thành công", productService.getById(id)));
    }

    @PostMapping("/addProduct")
    public ResponseEntity<Response> addProduct(
            @RequestParam("productName") String productName,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam(value = "quantity", defaultValue = "0") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Integer status,
            @RequestParam(value = "description", defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        var in = new ProductInput(null, productName, quantity, unitPrice, storage.store(imageFile),
                description, discount, status, categoryId);
        return ResponseEntity.ok(Response.ok("Thêm thành công", productService.create(in)));
    }

    @PutMapping("/updateProduct")
    public ResponseEntity<Response> updateProduct(
            @RequestParam("productId") Long productId,
            @RequestParam("productName") String productName,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam(value = "quantity", defaultValue = "0") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Integer status,
            @RequestParam(value = "description", defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        var in = new ProductInput(productId, productName, quantity, unitPrice, storage.store(imageFile),
                description, discount, status, categoryId);
        return ResponseEntity.ok(Response.ok("Cập nhật thành công", productService.update(in)));
    }

    @DeleteMapping("/deleteProduct")
    public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
        return ResponseEntity.ok(Response.ok("Xóa thành công", productService.delete(productId)));
    }
}
