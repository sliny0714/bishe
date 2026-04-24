package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.SupplierOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SupplierOrderMapper extends BaseMapper<SupplierOrder> {

    /**
     * 按供应商ID和订单状态查询
     */
    List<SupplierOrder> selectBySupplierIdAndStatus(
            @Param("supplierId") Long supplierId,
            @Param("status") Integer status);

    /**
     * 按订单编号查询
     */
    SupplierOrder selectByOrderNo(@Param("orderNo") String orderNo);
}