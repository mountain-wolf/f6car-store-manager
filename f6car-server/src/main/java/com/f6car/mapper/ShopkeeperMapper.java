package com.f6car.mapper;

import com.f6car.entity.Shopkeeper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ShopkeeperMapper {
    /**
     * 根据电话号码查询店长
     * @param phone
     * @return
     */
    @Select("select * from shopkeeper where phone = #{phone}")
    Shopkeeper getByPhone(String phone);
}
