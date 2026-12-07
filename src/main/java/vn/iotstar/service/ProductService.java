package vn.iotstar.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.exception.ApiException;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.ProductInput;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repo;
    private final CategoryRepository categoryRepo;

    public List<Product> findAll() {
        return repo.findAll(Sort.by("productId"));
    }

    public List<Product> findAllByPriceAsc() {
        return repo.findAllByOrderByUnitPriceAsc();
    }

    public List<Product> findByCategory(Long categoryId) {
        return repo.findByCategory_CategoryIdOrderByUnitPriceAsc(categoryId);
    }

    public Optional<Product> findById(Long id) {
        return repo.findById(id);
    }

    public Product getById(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy Product id=" + id));
    }

    public PageResult<Product> search(String keyword, Integer page, Integer size) {
        Pageable p = PageRequest.of(Math.max(page == null ? 0 : page, 0),
                Math.min(Math.max(size == null ? 5 : size, 1), 100), Sort.by(Sort.Direction.DESC, "productId"));
        return PageResult.of(repo.findByProductNameContainingIgnoreCase(keyword == null ? "" : keyword.trim(), p));
    }

    @Transactional
    public Product create(ProductInput in) {
        validate(in);
        repo.findByProductNameIgnoreCase(in.productName().trim()).ifPresent(o -> {
            throw ApiException.badRequest("Sản phẩm này đã tồn tại trong hệ thống");
        });
        Product p = new Product();
        p.setCreateDate(LocalDateTime.now());
        apply(p, in);
        return repo.save(p);
    }

    @Transactional
    public Product update(ProductInput in) {
        if (in.productId() == null) throw ApiException.badRequest("Thiếu productId");
        validate(in);
        Product p = getById(in.productId());
        repo.findByProductNameIgnoreCase(in.productName().trim())
                .filter(o -> !o.getProductId().equals(p.getProductId()))
                .ifPresent(o -> { throw ApiException.badRequest("Tên sản phẩm đã được dùng"); });
        apply(p, in);
        return repo.save(p);
    }

    @Transactional
    public Product delete(Long id) {
        Product p = getById(id);
        repo.delete(p);
        return p;
    }

    private void apply(Product p, ProductInput in) {
        Category c = categoryRepo.findById(in.categoryId())
                .orElseThrow(() -> ApiException.badRequest("Category không tồn tại"));
        p.setProductName(in.productName().trim());
        p.setQuantity(in.quantity() == null ? 0 : in.quantity());
        p.setUnitPrice(in.unitPrice());
        p.setDiscount(in.discount() == null ? 0.0 : in.discount());
        p.setDescription(in.description() == null ? "" : in.description());
        p.setStatus(in.status() == null ? 1 : in.status());
        p.setCategory(c);
        if (in.images() != null && !in.images().isBlank()) p.setImages(in.images());   // null -> giữ ảnh cũ
    }

    private void validate(ProductInput in) {
        if (in.productName() == null || in.productName().isBlank())
            throw ApiException.badRequest("Tên sản phẩm không được để trống");
        if (in.categoryId() == null) throw ApiException.badRequest("Vui lòng chọn Category");
        if (in.unitPrice() == null || in.unitPrice() < 0) throw ApiException.badRequest("Đơn giá không hợp lệ");
        if (in.quantity() != null && in.quantity() < 0) throw ApiException.badRequest("Số lượng không hợp lệ");
        if (in.discount() != null && (in.discount() < 0 || in.discount() > 100))
            throw ApiException.badRequest("Giảm giá phải từ 0 đến 100 (%)");
    }
}
