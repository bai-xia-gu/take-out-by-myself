package com.baixiagu.takeout.address.mapper;

import com.baixiagu.takeout.address.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * address 表
 */
@Mapper
public interface AddressMapper {


    Address selectByIdAndUser(@Param("addressId") Long addressId,
                              @Param("userId") Long userId);

    Address selectDefaultByUser(@Param("userId") Long userId);
}
