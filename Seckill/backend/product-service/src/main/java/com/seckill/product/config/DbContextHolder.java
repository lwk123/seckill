package com.seckill.product.config;

public class DbContextHolder {

    public enum DbType {
        PRIMARY,
        READ
    }

    private static final ThreadLocal<DbType> contextHolder = new ThreadLocal<>();

    public static void setDbType(DbType dbType) {
        if (dbType == null) {
            throw new NullPointerException();
        }
        contextHolder.set(dbType);
    }

    public static DbType getDbType() {
        return contextHolder.get() == null ? DbType.PRIMARY : contextHolder.get();
    }

    public static void clearDbType() {
        contextHolder.remove();
    }
}