package com.sky.annotation;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
* 自定义注解，用于标识那个方法需要进行字段的自动填充
* */
@Target(ElementType.METHOD)//指定这个注解只能加载方法上面
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    //指定数据库的操作类型:Update ,Insert
    OperationType value();
}
