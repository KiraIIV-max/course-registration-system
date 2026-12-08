package com.courseregistration.grade.aspect;

import org.aspectj.lang.ProceedingJoinPoint;

import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class ExecutionTimeAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(
                ExecutionTimeAspect.class
            );

    @Around(
        "execution(public * "
        + "com.courseregistration.grade.service..*(..))"
    )
    public Object measureExecutionTime(

            ProceedingJoinPoint joinPoint

    ) throws Throwable {

        long startTime = System.nanoTime();

        String className =
                joinPoint.getSignature()
                        .getDeclaringType()
                        .getSimpleName();

        String methodName =
                joinPoint.getSignature().getName();

        try {

            return joinPoint.proceed();

        } finally {

            long endTime = System.nanoTime();

            long executionTime =
                    TimeUnit.NANOSECONDS.toMillis(
                        endTime - startTime
                    );

            logger.info(

                "[EXECUTION TIME AOP] {}.{} took {} ms",

                className,

                methodName,

                executionTime
            );
        }
    }
}
