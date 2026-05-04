package com.zqfarm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.common.result.Result;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.dto.ProductDTO;
import com.zqfarm.entity.enums.ProductCategory;
import com.zqfarm.entity.enums.ProductStatus;
import com.zqfarm.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "产品管理", description = "产品相关接口")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "发布产品")
    @PostMapping
    public Result<Product> createProduct(
            @Valid @RequestBody ProductDTO productDTO,
            @RequestParam Long farmId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        Product product = productService.createProduct(productDTO, farmId, userId != null ? userId : 1L);
        return Result.success(product, "产品创建成功");
    }

    @Operation(summary = "更新产品")
    @PutMapping("/{id}")
    public Result<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        Product product = productService.updateProduct(id, productDTO);
        return Result.success(product, "产品更新成功");
    }

    @Operation(summary = "获取产品列表")
    @GetMapping
    public Result<Page<Product>> listProducts(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "农场ID") @RequestParam(required = false) Long farmId,
            @Parameter(description = "产品分类") @RequestParam(required = false) ProductCategory category,
            @Parameter(description = "产品状态") @RequestParam(required = false) ProductStatus status,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "省份") @RequestParam(required = false) String province,
            @Parameter(description = "城市") @RequestParam(required = false) String city) {
        Page<Product> page = productService.listProducts(pageNum, pageSize, farmId, category, status, keyword, province, city);
        return Result.success(page);
    }

    @Operation(summary = "获取产品详情")
    @GetMapping("/{id}")
    public Result<Product> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return Result.success(product);
    }

    @Operation(summary = "产品上架")
    @PutMapping("/{id}/list")
    public Result<Product> listProduct(@PathVariable Long id) {
        Product product = productService.listProduct(id);
        return Result.success(product, "产品上架成功");
    }

    @Operation(summary = "产品下架")
    @PutMapping("/{id}/off-shelf")
    public Result<Product> offShelfProduct(@PathVariable Long id) {
        Product product = productService.offShelfProduct(id);
        return Result.success(product, "产品下架成功");
    }

    @Operation(summary = "检查产品是否可以上架")
    @GetMapping("/{id}/can-list")
    public Result<Boolean> canBeListed(@PathVariable Long id) {
        boolean canList = productService.canBeListed(id);
        return Result.success(canList);
    }
}
