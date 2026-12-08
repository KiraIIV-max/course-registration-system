package com.courseregistration.grade.aspect;

import org.aspectj.lang.JoinPoint;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(LoggingAspect.class);

    @Before(
        "execution(public * "
        + "com.courseregistration.grade.service..*(..))"
    )
    public void logMethodExecution(JoinPoint joinPoint) {

        String className =
                joinPoint.getSignature()
                        .getDeclaringType()
                        .getSimpleName();

        String methodName =
                joinPoint.getSignature().getName();

        logger.info(

            "[LOGGING AOP] Executing {}.{}",

            className,

            methodName
        );
    }
}
