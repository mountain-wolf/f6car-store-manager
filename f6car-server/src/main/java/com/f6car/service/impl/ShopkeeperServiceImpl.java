package com.f6car.service.impl;

import com.f6car.constant.MessageConstant;
import com.f6car.constant.StatusConstant;
import com.f6car.dto.ShopkeeperLoginDTO;
import com.f6car.entity.Shopkeeper;
import com.f6car.exception.AccountLockedException;
import com.f6car.exception.AccountNotFoundException;
import com.f6car.exception.PasswordErrorException;
import com.f6car.mapper.ShopkeeperMapper;
import com.f6car.service.ShopkeeperService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Slf4j
@Service
public class ShopkeeperServiceImpl implements ShopkeeperService {
    @Autowired
    private ShopkeeperMapper shopkeeperMapper;

    /**
     * 店长登录
     *
     * @param shopkeeperLoginDTO
     * @return
     */
    public Shopkeeper login(ShopkeeperLoginDTO shopkeeperLoginDTO) {
        String phone = shopkeeperLoginDTO.getPhone();
        String password = shopkeeperLoginDTO.getPassword();

        log.info("尝试登录 - 手机号: {}, 原始密码: {}", phone, password);

        //1、根据用户名查询数据库中的数据
        Shopkeeper shopkeeper = shopkeeperMapper.getByPhone(phone);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (shopkeeper == null) {
            //账号不存在
            log.error("账号不存在: {}", phone);
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        //对前端传过来的明文密码进行md5加密处理
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(shopkeeper.getPassword())) {
            //密码错误
            log.error("密码错误 - 输入密码MD5: {}, 数据库密码: {}", password, shopkeeper.getPassword());
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (shopkeeper.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            log.error("账号被锁定: {}", phone);
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        log.info("登录成功: {}", phone);
        return shopkeeper;
    }
}
