package com.baixiagu.takeout.refund.mapper;

import com.baixiagu.takeout.merchant.vo.AdminRefundVO;
import com.baixiagu.takeout.order.vo.RefundBriefVO;
import com.baixiagu.takeout.refund.entity.Refund;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * refund 表
 */
@Mapper
public interface RefundMapper {

    /**
     * 根据订单ID查询退款摘要
     * @param orderId 订单ID
     * @return 退款摘要列表
     */
    List<RefundBriefVO> selectBriefByOrderId(@Param("orderId") Long orderId);

    /**
     * 插入退款记录
     * @param refund 退款记录
     * @return 影响的行数
     */
    int insert(Refund refund);

    /**
     * 查询管理员退款记录分页列表
     * @param shopId 店铺ID
     * @param status 退款状态
     * @return 退款记录分页列表
     */
    List<AdminRefundVO> selectAdminPage(@Param("shopId") Long shopId,
                                        @Param("status") String status);
}
