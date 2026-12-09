package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

//自定义切面，实现公共字段的自动填充
@Aspect
@Component
@Slf4j
public class AutoFillAspect {


    /*
    * 切入点
    * */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointcut(){


    }

    @Before(" autoFillPointcut()")//前置通知通知中的公共字段进行赋值
    public void autoFill(JoinPoint joinPoint) throws InvocationTargetException, IllegalAccessException {
        log.info("开始进行公共字段的自动填充......");
        //前置通知来对字段进行自动填充
        //1.获取到当前被拦截的方法上的数据库类型
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();//方法的签名
        Method method = signature.getMethod();
      AutoFill autoFill = method.getAnnotation(AutoFill.class);//获取方法的注解
      OperationType operationType = autoFill.value();//获取数据库的操作类型

        //2.获取到当前被拦截方法的参数--实体类对象
        Object[] args = joinPoint.getArgs();
        if(args == null || args.length == 0){
            return;
        }
        Object entity = args[0];


        //3.为实体对象的公共属性来赋值，准备赋值的数据
       LocalDateTime now =  LocalDateTime.now();
       Long currentId = BaseContext.getCurrentId();

        //4.根据当前不同的操作类型行 为对应的属性进行赋值，通过反射来赋值
        if(operationType == OperationType.INSERT){
            //未4个公共字段来赋值
            try {
                Method setCreateTime = entity.getClass().getDeclaredMethod("setCreateTime",LocalDateTime.class);
              Method setCreateUser =  entity.getClass().getDeclaredMethod("setCreateUser",Long.class);
               Method setUpdateTime =   entity.getClass().getDeclaredMethod("setUpdateTime",LocalDateTime.class);
              Method setUpdateUser =  entity.getClass().getDeclaredMethod("setUpdateUser",Long.class);
            //根据反射为对象属性赋值
                setCreateTime.invoke(entity,now);
                setCreateUser.invoke(entity,currentId);
                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currentId);


            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }else if(operationType == OperationType.UPDATE){
            //为两个字段赋值
            try {
                Method setUpdateTime =   entity.getClass().getDeclaredMethod("setUpdateTime",LocalDateTime.class);
                Method setUpdateUser =  entity.getClass().getDeclaredMethod("setUpdateUser",Long.class);
                //根据反射为对象属性赋值
                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currentId);


            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }

    }
}
