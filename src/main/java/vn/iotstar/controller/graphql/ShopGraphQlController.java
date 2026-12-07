package vn.iotstar.controller.graphql;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.ProductInput;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;

@Controller
@RequiredArgsConstructor
public class ShopGraphQlController {
    private final CategoryService categoryService;
    private final ProductService productService;

    // ---------- Query: Category ----------
    @QueryMapping
    public List<Category> categories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResult<Category> categoriesPage(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        return categoryService.search(keyword, page, size);
    }

    // ---------- Query: Product ----------
    @QueryMapping
    public List<Product> products() {
        return productService.findAll();
    }

    @QueryMapping
    public List<Product> productsByPriceAsc() {
        return productService.findAllByPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productService.findByCategory(categoryId);
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResult<Product> productsPage(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        return productService.search(keyword, page, size);
    }

    // ---------- Mutation: Category ----------
    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        return categoryService.create(input);
    }

    @MutationMapping
    public Category updateCategory(@Argument CategoryInput input) {
        return categoryService.update(input);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        categoryService.delete(id);
        return true;
    }

    // ---------- Mutation: Product ----------
    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        return productService.create(input);
    }

    @MutationMapping
    public Product updateProduct(@Argument ProductInput input) {
        return productService.update(input);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        productService.delete(id);
        return true;
    }
}
