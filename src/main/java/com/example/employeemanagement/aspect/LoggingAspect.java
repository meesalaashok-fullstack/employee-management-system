
package com.example.employeemanagement.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.example.employeemanagement.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        String methodName =
                joinPoint.getSignature().toShortString();

        long startTime = System.nanoTime();

        log.info("Method execution started: {}", methodName);

        try {

            Object result = joinPoint.proceed();

            long executionTime =
                    (System.nanoTime() - startTime) / 1_000_000;

            log.info(
                    "Method execution completed: {} | Time: {} ms",
                    methodName,
                    executionTime
            );

            return result;

        } catch (Throwable exception) {

            log.error(
                    "Exception occurred in method: {} | Error: {}",
                    methodName,
                    exception.getMessage()
            );

            throw exception;
        }
    }
}
