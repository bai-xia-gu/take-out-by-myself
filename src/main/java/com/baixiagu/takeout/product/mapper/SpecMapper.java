package com.baixiagu.takeout.product.mapper;

import com.baixiagu.takeout.merchant.dto.AdminSpecRow;
import com.baixiagu.takeout.product.entity.SpecGroup;
import com.baixiagu.takeout.product.entity.SpecOption;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
//这个是用于操作规格组和规格选项的Mapper
/**
 * spec_group / spec_option 表
 */
@Mapper
public interface SpecMapper {

    List<AdminSpecRow> selectRowsByProductIds(@Param("productIds") List<Long> productIds);

    int insertGroup(SpecGroup group);

    int insertOption(SpecOption option);

    void deleteOptionsByProductId(Long productId);

    void deleteGroupsByProductId(Long productId);
}
