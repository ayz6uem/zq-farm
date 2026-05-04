package com.zqfarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.FarmMapper;
import com.zqfarm.dao.mapper.ProductMapper;
import com.zqfarm.entity.Farm;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.dto.ProductDTO;
import com.zqfarm.entity.enums.FarmStatus;
import com.zqfarm.entity.enums.ProductCategory;
import com.zqfarm.entity.enums.ProductStatus;
import com.zqfarm.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final FarmMapper farmMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String STOCK_LOCK_PREFIX = "farm:stock:lock:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Product createProduct(ProductDTO productDTO, Long farmId, Long ownerId) {
        Farm farm = farmMapper.selectById(farmId);
        if (farm == null) {
            throw BusinessException.of(404, "农场不存在");
        }

        if (!FarmStatus.APPROVED.equals(farm.getStatus())) {
            throw BusinessException.of("农场未通过审核，无法发布产品");
        }

        if (!ownerId.equals(farm.getOwnerId())) {
            throw BusinessException.of(403, "无权限操作此农场");
        }

        Product product = new Product();
        BeanUtil.copyProperties(productDTO, product);
        product.setFarmId(farmId);
        product.setStatus(ProductStatus.OFF_SHELF);
        product.setSoldQuantity(0);

        if (productDTO.getImageUrls() != null && !productDTO.getImageUrls().isEmpty()) {
            product.setImages(JSONUtil.toJsonStr(productDTO.getImageUrls()));
        }

        this.save(product);
        log.info("产品创建成功: productId={}, name={}", product.getId(), product.getName());
        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "product", key = "#productId")
    public Product updateProduct(Long productId, ProductDTO productDTO) {
        Product existProduct = this.getById(productId);
        if (existProduct == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        BeanUtil.copyProperties(productDTO, existProduct, "id", "farmId", "status",
                "soldQuantity", "createdAt");

        if (productDTO.getImageUrls() != null) {
            existProduct.setImages(JSONUtil.toJsonStr(productDTO.getImageUrls()));
        }

        this.updateById(existProduct);
        log.info("产品更新成功: productId={}", productId);
        return existProduct;
    }

    @Override
    @Cacheable(value = "product", key = "#productId")
    public Product getProductById(Long productId) {
        Product product = this.getById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }
        return product;
    }

    @Override
    public Page<Product> listProducts(int pageNum, int pageSize, Long farmId,
                                       ProductCategory category, ProductStatus status,
                                       String keyword, String province, String city) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        if (farmId != null) {
            wrapper.eq(Product::getFarmId, farmId);
        }
        if (category != null) {
            wrapper.eq(Product::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getDescription, keyword)
                    .or().like(Product::getVariety, keyword));
        }

        wrapper.orderByDesc(Product::getCreatedAt);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "product", key = "#productId")
    public Product updateProductStatus(Long productId, ProductStatus status) {
        Product product = this.getById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        product.setStatus(status);
        this.updateById(product);
        log.info("产品状态更新成功: productId={}, status={}", productId, status);
        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "product", key = "#productId")
    public Product listProduct(Long productId) {
        Product product = this.getById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        if (!canBeListed(productId)) {
            throw BusinessException.of("产品上架需要至少一条生产记录和一份合格的质检报告");
        }

        if (!product.hasStock()) {
            throw BusinessException.of("库存不足，无法上架");
        }

        product.setStatus(ProductStatus.ON_SALE);
        this.updateById(product);
        log.info("产品上架成功: productId={}", productId);
        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "product", key = "#productId")
    public Product offShelfProduct(Long productId) {
        Product product = this.getById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        if (!ProductStatus.ON_SALE.equals(product.getStatus()) && !ProductStatus.SOLD_OUT.equals(product.getStatus())) {
            throw BusinessException.of("该产品不在可下架状态");
        }

        product.setStatus(ProductStatus.OFF_SHELF);
        this.updateById(product);
        log.info("产品下架成功: productId={}", productId);
        return product;
    }

    @Override
    public boolean canBeListed(Long productId) {
        int productionRecordCount = baseMapper.countProductionRecords(productId);
        int passedQualityTestCount = baseMapper.countPassedQualityTests(productId);

        log.info("产品上架检查: productId={}, productionRecords={}, passedTests={}",
                productId, productionRecordCount, passedQualityTestCount);

        return productionRecordCount >= 1 && passedQualityTestCount >= 1;
    }

    @Override
    public boolean checkStock(Long productId, int quantity) {
        Product product = this.getById(productId);
        return product != null && product.sufficientStock(quantity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseStock(Long productId, int quantity) {
        String lockKey = STOCK_LOCK_PREFIX + productId;
        boolean locked = false;

        try {
            locked = Boolean.TRUE.equals(
                    redisTemplate.opsForValue().setIfAbsent(lockKey, 1, 30, TimeUnit.SECONDS)
            );

            if (!locked) {
                throw BusinessException.of("库存扣减繁忙，请稍后重试");
            }

            int updated = baseMapper.decreaseStock(productId, quantity);
            if (updated == 0) {
                throw BusinessException.of("库存不足");
            }

            log.info("库存扣减成功: productId={}, quantity={}", productId, quantity);
        } finally {
            if (locked) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseStock(Long productId, int quantity) {
        int updated = baseMapper.increaseStock(productId, quantity);
        if (updated == 0) {
            log.warn("库存恢复失败: productId={}, quantity={}", productId, quantity);
            return;
        }
        log.info("库存恢复成功: productId={}, quantity={}", productId, quantity);
    }
}
