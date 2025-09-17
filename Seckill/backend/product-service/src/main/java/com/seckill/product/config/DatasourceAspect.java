package com.seckill.product.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class DatasourceAspect {

    @Pointcut("execution(* com.seckill.product.repository..*.*(..))")
    public void repositoryPointcut() {}

    @Before("repositoryPointcut()")
    public void beforeSwitchDatasource(JoinPoint joinPoint) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        
        String methodName = method.getName().toLowerCase();
        
        if (methodName.startsWith("get") || methodName.startsWith("find") 
                || methodName.startsWith("query") || methodName.startsWith("select")
                || methodName.startsWith("count") || methodName.startsWith("list")) {
            DbContextHolder.setDbType(DbContextHolder.DbType.READ);
        } else {
            DbContextHolder.setDbType(DbContextHolder.DbType.PRIMARY);
        }
    }

    @After("repositoryPointcut()")
    public void afterSwitchDatasource(JoinPoint joinPoint) {
        DbContextHolder.clearDbType();
    }
}