package com.baixiagu.takeout.product.mapper;

import com.baixiagu.takeout.merchant.vo.AdminProductVO;
import com.baixiagu.takeout.product.dto.ProductSearchQuery;
import com.baixiagu.takeout.product.entity.Product;
import com.baixiagu.takeout.product.vo.ProductSearchVO;
import com.baixiagu.takeout.product.vo.ProductVO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * product 表
 */
@Mapper
public interface ProductMapper {

    // TODO 方法名与 resources/mapper/ProductMapper.xml 的 id 一一对应
    List<AdminProductVO> selectAdminPage(@Param("shopId") Long shopId,
                                         @Param("keyword") String keyword,
                                         @Param("categoryId") Long categoryId,
                                         @Param("status") String status);
    int selectMaxSort(@Param("shopId") Long shopId);

    int insert(Product product);

    Product selectById(@Param("productId") Long productId);

    int update(Product product);

    void updateStatus(@Param("productId") Long productId,
                      @Param("status") String status);

    void updateSoldOut(@Param("productId") Long productId,
                       @Param("soldOut") int soldOut);

    int countOrderItems(@Param("productId") Long productId);

    void deleteById(@Param("shopId") Long shopId,
                     @Param("productId") Long productId);

    List<ProductVO> selectMenuByShopId(@Param("shopId") Long shopId);

    ProductVO selectDetailById(@Param("productId") Long productId);

    List<ProductSearchVO> search(ProductSearchQuery query);
}
