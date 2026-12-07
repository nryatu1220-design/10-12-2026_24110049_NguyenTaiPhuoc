package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.exception.ApiException;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.PageResult;
import vn.iotstar.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repo;

    public List<Category> findAll() {
        return repo.findAll(Sort.by("categoryId"));
    }

    public Optional<Category> findById(Long id) {
        return repo.findById(id);
    }

    public Category getById(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy Category id=" + id));
    }

    public PageResult<Category> search(String keyword, Integer page, Integer size) {
        Pageable p = PageRequest.of(Math.max(page == null ? 0 : page, 0),
                Math.min(Math.max(size == null ? 5 : size, 1), 100), Sort.by(Sort.Direction.DESC, "categoryId"));
        return PageResult.of(repo.findByCategoryNameContainingIgnoreCase(keyword == null ? "" : keyword.trim(), p));
    }

    @Transactional
    public Category create(CategoryInput in) {
        String name = requireName(in.categoryName());
        if (repo.findByCategoryNameIgnoreCase(name).isPresent()) {
            throw ApiException.badRequest("Category đã tồn tại trong hệ thống");
        }
        Category c = new Category();
        c.setCategoryName(name);
        c.setIcon(blank(in.icon()) ? null : in.icon());
        return repo.save(c);
    }

    @Transactional
    public Category update(CategoryInput in) {
        if (in.categoryId() == null) throw ApiException.badRequest("Thiếu categoryId");
        Category c = getById(in.categoryId());
        String name = requireName(in.categoryName());
        repo.findByCategoryNameIgnoreCase(name)
                .filter(o -> !o.getCategoryId().equals(c.getCategoryId()))
                .ifPresent(o -> { throw ApiException.badRequest("Tên Category đã được dùng"); });
        c.setCategoryName(name);
        if (!blank(in.icon())) c.setIcon(in.icon());   // không gửi icon -> giữ icon cũ
        return repo.save(c);
    }

    @Transactional
    public Category delete(Long id) {
        Category c = getById(id);
        repo.delete(c);   // cascade ALL: xóa luôn các product thuộc category
        return c;
    }

    private static String requireName(String name) {
        if (blank(name)) throw ApiException.badRequest("Tên Category không được để trống");
        return name.trim();
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
