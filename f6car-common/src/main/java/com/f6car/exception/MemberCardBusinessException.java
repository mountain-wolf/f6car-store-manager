package com.f6car.exception;

/**
 * 会员卡业务异常
 * <p>
 * 用于扣卡次数不足、年卡已过期、卡不存在等会员卡相关业务错误。
 * 继承 BaseException，由全局异常处理器统一捕获并返回 Result.error(msg)。
 * </p>
 */
public class MemberCardBusinessException extends BaseException {

    public MemberCardBusinessException() {
    }

    public MemberCardBusinessException(String msg) {
        super(msg);
    }
}
