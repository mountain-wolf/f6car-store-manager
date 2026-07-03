package com.f6car.service;

import com.f6car.dto.ShopkeeperLoginDTO;
import com.f6car.entity.Shopkeeper;

public interface ShopkeeperService {
    /**
     * 店长登录
     * @param shopkeeperLoginDTO
     * @return
     */
    Shopkeeper login(ShopkeeperLoginDTO shopkeeperLoginDTO);
}
