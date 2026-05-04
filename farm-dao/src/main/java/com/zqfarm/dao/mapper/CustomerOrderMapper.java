package com.zqfarm.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zqfarm.entity.CustomerOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CustomerOrderMapper extends BaseMapper<CustomerOrder> {

    @Select("SELECT * FROM customer_order WHERE order_no = #{orderNo}")
    Optional<CustomerOrder> findByOrderNo(@Param("orderNo") String orderNo);

    @Select("SELECT * FROM customer_order WHERE customer_id = #{customerId} ORDER BY created_at DESC")
    List<CustomerOrder> findByCustomerId(@Param("customerId") Long customerId);

    @Select("SELECT COUNT(*) FROM customer_order WHERE customer_id = #{customerId} AND status IN ('PENDING', 'CONFIRMED', 'PACKING')")
    int countActiveOrdersByCustomerId(@Param("customerId") Long customerId);
}
