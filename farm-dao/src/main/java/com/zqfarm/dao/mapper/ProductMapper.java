package com.zqfarm.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zqfarm.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    @Select("SELECT COUNT(*) FROM production_record WHERE product_id = #{productId}")
    int countProductionRecords(@Param("productId") Long productId);

    @Select("SELECT COUNT(*) FROM quality_test WHERE product_id = #{productId} AND overall_result = 'PASSED'")
    int countPassedQualityTests(@Param("productId") Long productId);

    @Update("UPDATE product SET stock = stock - #{quantity}, sold_quantity = sold_quantity + #{quantity} WHERE id = #{productId} AND stock >= #{quantity}")
    int decreaseStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    @Update("UPDATE product SET stock = stock + #{quantity}, sold_quantity = sold_quantity - #{quantity} WHERE id = #{productId} AND sold_quantity >= #{quantity}")
    int increaseStock(@Param("productId") Long productId, @Param("quantity") int quantity);
}
