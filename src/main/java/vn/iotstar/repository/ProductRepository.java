package vn.iotstar.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iotstar.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByProductNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<Product> findByProductNameIgnoreCase(String name);

    /** Tất cả sản phẩm, giá thấp -> cao */
    List<Product> findAllByOrderByUnitPriceAsc();

    /** Sản phẩm của 1 category, giá thấp -> cao */
    List<Product> findByCategory_CategoryIdOrderByUnitPriceAsc(Long categoryId);
}
