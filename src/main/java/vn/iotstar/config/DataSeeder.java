package vn.iotstar.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

/** Nạp dữ liệu mẫu khi bảng còn trống để trang chủ có gì đó để hiển thị. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final CategoryRepository categoryRepo;
    private final ProductRepository productRepo;

    @Override
    public void run(String... args) {
        if (categoryRepo.count() > 0) return;

        Category phone = cat("Điện thoại");
        Category laptop = cat("Laptop");
        Category home = cat("Đồ gia dụng");

        prod("iPhone 15", 22990000, 10, 5, phone, "Màn hình 6.1 inch, chip A16");
        prod("Samsung Galaxy S24", 19990000, 15, 10, phone, "Màn hình Dynamic AMOLED 2X");
        prod("Xiaomi Redmi Note 13", 5490000, 40, 0, phone, "Pin 5000 mAh, sạc nhanh");
        prod("Laptop Asus Vivobook 15", 14990000, 8, 0, laptop, "Core i5, RAM 16GB, SSD 512GB");
        prod("Laptop IBM W540", 9500000, 3, 15, laptop, "Workstation cũ, màn 15.6 inch");
        prod("Máy giặt LG 9kg", 8700000, 6, 0, home, "Inverter, giặt hơi nước");
        prod("Nồi chiên không dầu", 1890000, 25, 20, home, "Dung tích 5.5 lít");
    }

    private Category cat(String name) {
        Category c = new Category();
        c.setCategoryName(name);
        return categoryRepo.save(c);
    }

    private void prod(String name, double price, int qty, double discount, Category c, String desc) {
        Product p = new Product();
        p.setProductName(name);
        p.setUnitPrice(price);
        p.setQuantity(qty);
        p.setDiscount(discount);
        p.setDescription(desc);
        p.setStatus(1);
        p.setCategory(c);
        p.setCreateDate(LocalDateTime.now());
        productRepo.save(p);
    }
}
