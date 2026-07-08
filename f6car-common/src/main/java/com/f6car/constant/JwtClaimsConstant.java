package com.f6car.constant;

public class JwtClaimsConstant {

    /** JWT 声明：员工/用户 ID */
    public static final String EMP_ID = "empId";
    /** JWT 声明：用户 ID（微信端） */
    public static final String USER_ID = "userId";

    /** JWT 声明：token 类型，用于区分 access token 和 refresh token */
    public static final String TOKEN_TYPE = "tokenType";
    /** access token 类型值 */
    public static final String TOKEN_TYPE_ACCESS = "access";
    /** refresh token 类型值 */
    public static final String TOKEN_TYPE_REFRESH = "refresh";
    /** JWT 声明：refresh token 唯一标识（JWT ID），用于 Redis 存储与吊销 */
    public static final String REFRESH_JTI = "jti";

    //public static final String PHONE = "phone";
    //public static final String USERNAME = "username";
    //public static final String NAME = "name";

}
