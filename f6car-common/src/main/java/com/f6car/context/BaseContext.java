package com.f6car.context;

public class BaseContext {

    /** 当前登录员工 ID（shopkeeper.id） */
    public static ThreadLocal<Long> threadLocal = new ThreadLocal<>();

    /** 当前登录员工所属门店 ID（shopkeeper.shopId） */
    public static ThreadLocal<Long> shopIdThreadLocal = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        threadLocal.set(id);
    }

    public static Long getCurrentId() {
        return threadLocal.get();
    }

    public static void removeCurrentId() {
        threadLocal.remove();
    }

    /**
     * 设置当前请求所属门店 ID
     * @param shopId 门店 ID
     */
    public static void setCurrentShopId(Long shopId) {
        shopIdThreadLocal.set(shopId);
    }

    /**
     * 获取当前请求所属门店 ID
     * @return 门店 ID
     */
    public static Long getCurrentShopId() {
        return shopIdThreadLocal.get();
    }

    /**
     * 清除当前门店 ID（请求结束后必须调用，避免线程复用时数据污染）
     */
    public static void removeCurrentShopId() {
        shopIdThreadLocal.remove();
    }

}
