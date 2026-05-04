package com.zqfarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.dto.ProductDTO;
import com.zqfarm.entity.enums.ProductCategory;
import com.zqfarm.entity.enums.ProductStatus;

public interface ProductService {

    Product createProduct(ProductDTO productDTO, Long farmId, Long ownerId);

    Product updateProduct(Long productId, ProductDTO productDTO);

    Product getProductById(Long productId);

    Page<Product> listProducts(int pageNum, int pageSize, Long farmId,
                                 ProductCategory category, ProductStatus status,
                                 String keyword, String province, String city);

    Product updateProductStatus(Long productId, ProductStatus status);

    Product listProduct(Long productId);

    Product offShelfProduct(Long productId);

    boolean canBeListed(Long productId);

    boolean checkStock(Long productId, int quantity);

    void decreaseStock(Long productId, int quantity);

    void increaseStock(Long productId, int quantity);
}
