package com.baixiagu.takeout.refund.mapper;

import com.baixiagu.takeout.merchant.vo.AdminRefundVO;
import com.baixiagu.takeout.order.vo.RefundBriefVO;
import com.baixiagu.takeout.refund.entity.Refund;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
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

    /**
     * 根据退款记录ID查询退款记录
     * @param refundId 退款记录ID
     * @return 退款记录
     */
    Refund selectById(@Param("refundId") Long refundId);

    /**
     * 审批退款记录
     * @param refundId 退款记录ID
     * @param shopId 店铺ID
     * @return 影响的行数
     */
    int approve(@Param("refundId") Long refundId,
                @Param("shopId") Long shopId);

    /**
     * 拒绝退款记录
     * @param refundId 退款记录ID
     * @param shopId 店铺ID
     * @param rejectReason 拒绝原因
     * @return 影响的行数
     */
    int reject(@Param("refundId") Long refundId,
               @Param("shopId") Long shopId,
               @Param("rejectReason") String rejectReason);

    /**
     * 插入退款记录，如果订单不存在待审核退款记录
     * @param refund 退款记录
     * @return 影响的行数
     */
    int insertIfNoPending(Refund refund);

    /**
     * 根据订单ID查询退款记录
     * @param orderId 订单ID
     * @return 退款记录列表
     */
    List<Refund> selectByOrderId(@Param("orderId") Long orderId);
}
