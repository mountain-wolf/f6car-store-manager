package com.f6car.service.impl;

import com.f6car.constant.MessageConstant;
import com.f6car.constant.StatusConstant;
import com.f6car.dto.ShopkeeperLoginDTO;
import com.f6car.entity.Shopkeeper;
import com.f6car.exception.AccountLockedException;
import com.f6car.exception.AccountNotFoundException;
import com.f6car.exception.PasswordErrorException;
import com.f6car.mapper.ShopkeeperMapper;
import com.f6car.service.RsaCryptoService;
import com.f6car.service.ShopkeeperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;


@Slf4j
@Service
@RequiredArgsConstructor
public class ShopkeeperServiceImpl implements ShopkeeperService {
    private final ShopkeeperMapper shopkeeperMapper;
    private final RsaCryptoService rsaCryptoService;

    /**
     * 店长登录
     *
     * @param shopkeeperLoginDTO
     * @return
     */
    public Shopkeeper login(ShopkeeperLoginDTO shopkeeperLoginDTO) {
        String phone = shopkeeperLoginDTO.getPhone();
        String password = shopkeeperLoginDTO.getPassword();

        log.info("尝试登录 - 手机号: {}", phone);

        //1、根据用户名查询数据库中的数据
        Shopkeeper shopkeeper = shopkeeperMapper.getByPhone(phone);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (shopkeeper == null) {
            //账号不存在
            log.error("账号不存在: {}", phone);
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        //1. 使用 RSA 私钥解密前端传过来的密文，得到明文密码
        //2. 对明文密码进行 MD5 摘要，再与数据库中存储的 MD5 哈希值比对
        String plainPassword = rsaCryptoService.decrypt(password);
        if (plainPassword == null) {
            log.error("密码解密失败 - 手机号: {}", phone);
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }
        String md5Password = DigestUtils.md5DigestAsHex(plainPassword.getBytes(StandardCharsets.UTF_8));
        if (!md5Password.equals(shopkeeper.getPassword())) {
            //密码错误，日志中禁止输出任何密码哈希或明文
            log.error("密码错误 - 手机号: {}", phone);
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
