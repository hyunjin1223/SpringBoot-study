# AOP (Aspect-Oriented Programming)

## 공통 기능을 여러 클래스에서 사용하는 경우

로그 기록, 실행 시간 측정, 트랜잭션 처리처럼 여러 메서드에서 반복되는 기능이 있다.

이 기능을 각 메서드에 직접 작성하면 같은 코드가 반복되고, 공통 기능을 수정할 때 여러 부분을 변경해야 한다.

## AOP (관점 지향 프로그래밍)

AOP는 여러 클래스나 메서드에 공통으로 적용되는 기능을 핵심 비즈니스 로직과 분리하여 관리하는 프로그래밍 방식이다.

- **Aspect**: 공통 기능을 모아 둔 모듈
- **Advice**: 공통 기능의 동작과 실행 시점을 정의
- **Join Point**: Advice를 적용할 수 있는 실행 지점. Spring AOP에서는 메서드 실행을 의미한다.
- **Pointcut**: Advice를 적용할 Join Point를 선택하는 표현식

## 사용자 정의 어노테이션

이 프로젝트에서는 `@PrintExecutionTime`이 붙은 메서드를 실행 시간 측정 대상으로 지정한다.

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PrintExecutionTime {
}
```

- `@Target(ElementType.METHOD)`: 메서드에만 붙일 수 있다.
- `@Retention(RetentionPolicy.RUNTIME)`: 실행 중에도 어노테이션 정보를 확인할 수 있다.

## Aspect와 Advice

`@Aspect`를 사용해 공통 기능을 정의하는 클래스를 만든다. 아래 코드는 대상 메서드의 실행 전후 시간을 측정하는 `@Around` Advice다.

```java
@Component
@Aspect
public class PrintExecutionTimeAspect {

    @Around("@annotation(PrintExecutionTime)")
    public Object printExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        long start = System.currentTimeMillis();

        // 실제 대상 메서드를 실행한다.
        var result = joinPoint.proceed();

        long executionTime = System.currentTimeMillis() - start;

        System.out.println(
            joinPoint.toShortString() + " : " + executionTime + "ms"
        );

        return result;
    }
}
```

- `@annotation(PrintExecutionTime)`: 해당 어노테이션이 붙은 메서드를 Pointcut 대상으로 선택한다.
- `joinPoint.proceed()`: 실제 대상 메서드를 실행한다. 이 호출 전후에 공통 기능을 추가할 수 있다.

현재 예제는 대상 메서드가 정상적으로 반환된 경우 실행 시간을 출력한다. 예외가 발생해도 시간을 출력하려면 `joinPoint.proceed()`를 `try` 블록에서 호출하고, 시간 출력 코드를 `finally` 블록에 작성해야 한다.

## Advice 종류

Spring AOP에서 사용하는 주요 Advice는 다음과 같다.

| 어노테이션 | 실행 시점 |
|---|---|
| `@Before` | 대상 메서드 실행 전 |
| `@After` | 대상 메서드 실행 후 (정상 반환·예외 여부와 관계없이) |
| `@AfterReturning` | 대상 메서드가 정상적으로 반환된 후 |
| `@AfterThrowing` | 대상 메서드에서 예외가 발생한 후 |
| `@Around` | 대상 메서드 실행 전후를 모두 제어 |

현재 프로젝트의 `PrintExecutionTimeAspect`에는 위 다섯 종류의 Advice가 모두 구현되어 있다. 모두 `@PrintExecutionTime`이 붙은 메서드를 대상으로 하며, 앞의 코드 예제에서는 실행 시간 측정을 담당하는 `@Around` 부분만 보여 주었다.

## 실습 코드: 원주율 계산

`Pi` 클래스는 무작위 좌표를 원 안에 넣어 보는 몬테카를로 방식으로 원주율을 근사한다.

```java
@Component
public class Pi {
    @PrintExecutionTime
    double calculate(int points) {
        int circle = 0;

        for (long i = 0; i < points; i++) {
            double x = Math.random() * 2 - 1;
            double y = Math.random() * 2 - 1;

            if (x * x + y * y <= 1) {
                circle++;
            }
        }

        return 4.0 * circle / points;
    }
}
```

`@PrintExecutionTime`이 붙어 있으므로 `calculate()`가 Spring AOP 프록시를 통해 호출될 때 Aspect의 Advice가 함께 동작한다. 계산 횟수를 늘리면서 실행 시간과 원주율 근사값을 확인할 수 있다.

## 비동기 실행: @Async

`@Async`를 사용하면 메서드를 별도의 스레드에서 비동기로 실행할 수 있다. 비동기 기능을 사용하려면 `@EnableAsync`를 활성화해야 한다. 현재 프로젝트에서는 `Pi` 클래스에 `@EnableAsync`가 적용되어 있다.

```java
@Async
@PrintExecutionTime
CompletableFuture<Double> calculateAsync(int points) {
    int circle = 0;

    for (long i = 0; i < points; i++) {
        double x = Math.random() * 2 - 1;
        double y = Math.random() * 2 - 1;

        if (x * x + y * y <= 1) {
            circle++;
        }
    }

    return CompletableFuture.completedFuture(4.0 * circle / points);
}
```

현재 프로젝트에서는 `calculateAsync()`가 `CompletableFuture<Double>`을 반환한다. 호출 측에서는 계산이 진행되는 동안 다른 작업을 수행하고, Future를 통해 결과를 확인할 수 있다.

`PiAsyncApplication`은 `app.pi.enabled=true`일 때 실행되도록 설정되어 있다. 이 값은 `application.properties`에 등록되어 있다.

### @Async와 @PrintExecutionTime의 실행 순서

두 어노테이션이 함께 적용되면 기본 설정에서는 비동기 처리가 먼저 적용되고, 실행 시간 측정 Advice는 비동기 작업 스레드에서 실행된다.

- 비동기 작업을 실행 스레드로 전달한다.
- 작업이 시작되면 실행 시간 측정 Advice가 대상 메서드를 감싼다.
- 측정 시간에는 실제 메서드 실행 시간이 포함되며, 작업이 시작되기 전 대기 시간은 포함되지 않는다.

어노테이션을 코드에 작성한 순서가 Advice의 실행 순서를 결정하는 것은 아니다.

### 프록시 호출 시 주의사항

`@Async`와 Spring AOP Advice는 Spring이 만든 프록시를 통해 메서드가 호출될 때 적용된다.

- 다른 Bean에서 프록시를 통해 호출하면 Advice가 적용된다.
- 같은 클래스 안에서 자기 자신의 메서드를 직접 호출하면 프록시를 거치지 않아 Advice가 적용되지 않는다.

현재 `Pi` 클래스는 인터페이스를 구현하지 않아 CGLIB 프록시가 사용된다. CGLIB는 클래스를 상속해 프록시를 만들기 때문에 `private`, `final` 메서드에는 Advice를 적용할 수 없다. 현재 `calculate()`와 `calculateAsync()`는 package-private 메서드이며, 학습 예제에서는 적용 여부를 명확하게 확인할 수 있도록 `public`으로 선언하는 것이 좋다.

## Spring Boot 4의 AOP 의존성

현재 `build.gradle`에서는 Spring Boot 4의 AOP 기능을 위해 다음 의존성을 사용한다.

```gradle
implementation 'org.springframework.boot:spring-boot-starter-aspectj'
```

## 정리

- **AOP**: 공통 기능을 핵심 로직과 분리하여 관리하는 방식
- **Aspect**: 공통 기능을 모아 둔 모듈
- **Advice**: 공통 기능의 동작과 실행 시점을 정의
- **Pointcut**: Advice를 적용할 대상을 선택
- **Join Point**: Advice가 적용될 수 있는 실행 지점
- **@Around**: 대상 메서드 실행 전후를 제어
- **@Async**: 메서드를 비동기로 실행
- **프록시**: 대상 객체의 메서드 호출을 가로채 Advice를 적용하는 객체