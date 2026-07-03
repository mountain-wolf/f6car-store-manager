package com.f6car.controller.admin;

import com.f6car.constant.JwtClaimsConstant;
import com.f6car.dto.ShopkeeperLoginDTO;
import com.f6car.entity.Shopkeeper;
import com.f6car.properties.JwtProperties;
import com.f6car.result.Result;
import com.f6car.service.ShopkeeperService;
import com.f6car.utils.JwtUtil;
import com.f6car.vo.ShopkeeperLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Slf4j
@Tag(name = "店长相关接口")
public class ShopkeeperController {
    @Autowired
    private ShopkeeperService shopkeeperService;
    @Autowired
    private JwtProperties jwtProperties;

    @PostMapping("/login")
    @Operation(summary = "店长登录")
    public Result<ShopkeeperLoginVO> login(@RequestBody ShopkeeperLoginDTO shopkeeperLoginDTO) {
        log.info("店长登录：{}", shopkeeperLoginDTO);

        Shopkeeper shopkeeper = shopkeeperService.login(shopkeeperLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, shopkeeper.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        ShopkeeperLoginVO shopkeeperLoginVO = ShopkeeperLoginVO.builder()
                .id(shopkeeper.getId())
                .userName(shopkeeper.getUsername())
                .name(shopkeeper.getName())
                .phone(shopkeeper.getPhone())
                .token(token)
                .build();

        return Result.success(shopkeeperLoginVO);
    }

    @PostMapping("/logout")
    @Operation(summary = "员工退出")
    public Result<String> logout() {
        return Result.success();
    }


}
