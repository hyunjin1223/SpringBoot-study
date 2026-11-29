package com.example.demo;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class PrintExecutionTimeAspect {
    // 대상 메서드 실행 전후를 감싸 실행 시간을 측정한다.
    @Around("@annotation(PrintExecutionTime)")
    public Object printExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        var object = joinPoint.proceed();
        long executionTime = System.currentTimeMillis() - start;
        System.out.println("executed " + joinPoint.toShortString() + " with " + joinPoint.getArgs().length + " args in " + executionTime + "ms.");
        return object;
    }

    // 대상 메서드 실행 전에 호출된다.
    @Before("@annotation(PrintExecutionTime)")
    public void beforePrintExecutionTime(JoinPoint joinPoint) {
        System.out.println("before " + joinPoint.toShortString() + " with " + joinPoint.getArgs().length + " args.");
    }

    // 대상 메서드 실행 후에 호출된다.
    @After("@annotation(PrintExecutionTime)")
    public void afterPrintExecutionTime(JoinPoint joinPoint) {
        System.out.println("after " + joinPoint.toShortString() + " with " + joinPoint.getArgs().length + " args.");
    }

    // 대상 메서드가 정상적으로 값을 반환하면 호출된다.
    @AfterReturning(pointcut = "@annotation(PrintExecutionTime)", returning="result")
    public void afterReturningPrintExecutionTime(JoinPoint joinPoint, Object result) {
        System.out.println("afterReturning " + joinPoint.toShortString() + " with " + joinPoint.getArgs().length + " args returning " + result.toString());
    }

    // 대상 메서드에서 예외가 발생하면 호출된다.
    @AfterThrowing(pointcut = "@annotation(PrintExecutionTime)", throwing="ex")
    public void afterThrowingPrintExecutionTime(JoinPoint joinPoint, Exception ex) {
        System.out.println("afterThrowing " + joinPoint.toShortString() + " with " + joinPoint.getArgs().length + " args throwing " + ex.toString());
    }
}
