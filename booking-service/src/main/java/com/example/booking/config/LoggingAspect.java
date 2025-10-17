package com.example.booking.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.util.StopWatch;

@Slf4j
@Aspect
@Order(1)
@Configuration
public class LoggingAspect {

    @Around("execution(* com.example.booking.controller..*(..)) || " +
            "execution(* com.example.booking.service..*(..))")
    public Object logMethodExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();

        // Получаем информацию о классе и методе
        String className = methodSignature.getDeclaringType().getSimpleName();
        String methodName = methodSignature.getName();

        // Логируем вход в метод
        log.debug("==> {}.{}()", className, methodName);

        // Измеряем время выполнения
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        try {
            // Выполняем метод
            Object result = joinPoint.proceed();
            stopWatch.stop();

            // Логируем успешное выполнение
            log.debug("<== {}.{}() - выполнение заняло {} мс",
                    className, methodName, stopWatch.getTotalTimeMillis());

            return result;
        } catch (Exception e) {
            // Логируем ошибку
            log.error("<== {}.{}() - ошибка: {}",
                    className, methodName, e.getMessage(), e);
            throw e;
        }
    }
}