package vn.iotstar.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.Response;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.StorageService;

@Tag(name = "Category API")
@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryApiController {
    private final CategoryService categoryService;
    private final StorageService storage;

    @GetMapping
    public ResponseEntity<Response> getAll() {
        return ResponseEntity.ok(Response.ok("Thành công", categoryService.findAll()));
    }

    @GetMapping("/search")
    public ResponseEntity<Response> search(@RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(Response.ok("Thành công", categoryService.search(keyword, page, size)));
    }

    @PostMapping("/getCategory")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        return ResponseEntity.ok(Response.ok("Thành công", categoryService.getById(id)));
    }

    @PostMapping("/addCategory")
    public ResponseEntity<Response> addCategory(@RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        var created = categoryService.create(new CategoryInput(null, categoryName, storage.store(icon)));
        return ResponseEntity.ok(Response.ok("Thêm thành công", created));
    }

    @PutMapping("/updateCategory")
    public ResponseEntity<Response> updateCategory(@RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        var updated = categoryService.update(new CategoryInput(categoryId, categoryName, storage.store(icon)));
        return ResponseEntity.ok(Response.ok("Cập nhật thành công", updated));
    }

    @DeleteMapping("/deleteCategory")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        return ResponseEntity.ok(Response.ok("Xóa thành công", categoryService.delete(categoryId)));
    }
}
