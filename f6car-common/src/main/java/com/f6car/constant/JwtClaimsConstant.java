package com.f6car.constant;

public class JwtClaimsConstant {

    /** JWT 声明：员工/用户 ID */
    public static final String EMP_ID = "empId";
    /** JWT 声明：用户 ID（微信端） */
    public static final String USER_ID = "userId";
    /** JWT 声明：所属门店 ID */
    public static final String SHOP_ID = "shopId";
    /** JWT 声明：设备 ID，用于按设备粒度控制 token 失效 */
    public static final String DEVICE_ID = "deviceId";
    /** JWT 声明：token 版本号，同一设备重新登录后自增，用于使旧 token 失效 */
    public static final String TOKEN_VERSION = "tokenVersion";

}
