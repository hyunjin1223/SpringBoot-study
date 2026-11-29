# Lombok

## 일반적인 Java 클래스 작성 방식

Java에서 객체를 만들 때 필드에 접근하기 위한 Getter와 Setter, 생성자, `toString()`, `equals()`, `hashCode()` 등을 직접 작성하면 코드가 길어진다.

```java
public class Product {
    private String name;
    private String description;
    private int price;

    public Product() {
    }

    public Product(String name, String description, int price) {
        this.name = name;
        this.description = description;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // 나머지 Getter와 Setter도 직접 작성해야 한다.
}
```

## Lombok

Lombok은 어노테이션을 사용하여 반복적으로 작성하는 코드를 컴파일 시점에 자동으로 생성해 주는 라이브러리다.

Getter, Setter, 생성자, `toString()`, `equals()`, `hashCode()` 등을 간단하게 작성할 수 있다.

## 주요 어노테이션

### @Getter와 @Setter

필드의 Getter와 Setter를 생성한다.

```java
@Getter
@Setter
public class Product {
    private String name;
    private int price;
}
```

### @ToString

객체의 필드 값을 문자열로 확인할 수 있도록 `toString()`을 생성한다.

```java
@ToString
public class Product {
    private String name;
    private int price;
}
```

### @EqualsAndHashCode

`equals()`와 `hashCode()`를 생성한다. `of` 옵션으로 비교에 사용할 필드를 지정할 수 있다.

```java
@EqualsAndHashCode(of = {"name", "price"})
public class Product {
    private String name;
    private String description;
    private int price;
}
```

위 설정에서는 `name`과 `price`를 기준으로 객체의 동등성을 비교한다. `description` 값이 달라도 두 필드가 같으면 같은 객체로 판단할 수 있다.

### @Data

`@Data`는 다음 어노테이션을 조합한 것과 같은 기능을 제공한다.

- `@Getter`
- `@Setter`
- `@ToString`
- `@EqualsAndHashCode`
- `@RequiredArgsConstructor`

```java
@Data
public class Product {
    private String name;
    private String description;
    private int price;
}
```

### 생성자 어노테이션

| 어노테이션 | 생성되는 생성자 |
|---|---|
| `@NoArgsConstructor` | 기본 생성자 |
| `@AllArgsConstructor` | 모든 필드를 매개변수로 받는 생성자 |
| `@RequiredArgsConstructor` | 초기화되지 않은 `final` 필드와 `@NonNull` 필드를 매개변수로 받는 생성자 |

### @Builder

Builder 패턴으로 객체를 생성할 수 있도록 한다.

```java
@Builder
public class Product {
    private String name;
    private String description;
    private int price;
}
```

```java
Product product = Product.builder()
        .name("바나나")
        .description("맛있는 상품")
        .price(1000)
        .build();
```

생성자에 매개변수를 전달하는 방식보다 각 값이 어떤 필드에 들어가는지 확인하기 쉽다.

## 실제 프로젝트의 Product 클래스

현재 프로젝트에서는 여러 Lombok 어노테이션을 함께 사용한다.

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(of = {"name", "price"})
public class Product {
    private String name;
    private String description;
    private int price;
}
```

`@Data`에는 기본적으로 `@EqualsAndHashCode` 기능도 포함되어 있다. 여기에 `@EqualsAndHashCode(of = {"name", "price"})`를 명시하면 동등성 비교에 사용할 필드를 `name`과 `price`로 지정한다. 따라서 `description` 값은 `equals()`와 `hashCode()` 계산에 포함되지 않는다.

실제 도메인 클래스에서는 `@Data`가 Setter와 `equals()`, `hashCode()`까지 한 번에 생성하므로, 필요한 기능만 `@Getter`, `@ToString` 등으로 조합하는 편이 더 적절할 수 있다.

`LombokApplication`에서는 Builder, 전체 생성자, Setter를 이용해 객체를 만들고 `toString()`과 `equals()` 결과를 비교한다.

## 로깅: @Slf4j

`@Slf4j`는 SLF4J Logger를 자동으로 생성한다. 별도로 Logger 객체를 선언하지 않고 `log` 필드를 사용할 수 있다.

```java
@Slf4j
public class LogApplication {
    public void printLog() {
        log.trace("상세 로그");
        log.debug("디버그 로그");
        log.info("일반 정보");
        log.warn("주의 메시지");
        log.error("오류 메시지");
    }
}
```

주요 로그 레벨은 다음과 같다.

| 레벨 | 용도 |
|---|---|
| TRACE | 가장 상세한 실행 정보 |
| DEBUG | 디버깅을 위한 정보 |
| INFO | 일반적인 실행 정보 |
| WARN | 주의가 필요한 상황 |
| ERROR | 오류가 발생한 상황 |

현재 `application.properties`에서는 기본 로그 레벨을 `INFO`로 설정하고 `LogApplication`은 `TRACE`까지 출력하도록 지정한다. 로그 파일은 `./log/app.log`에 기록하도록 설정되어 있다.

## 스케줄링: @Scheduled

`@Scheduled`는 Lombok 기능이 아니라 Spring Scheduling 기능이다. 현재 프로젝트에서는 로그 예제와 함께 일정한 간격으로 메서드를 실행하는 방법도 확인한다.

스케줄링을 사용하려면 애플리케이션 설정 클래스에 `@EnableScheduling`을 추가해야 한다.

```java
@EnableScheduling
@SpringBootApplication
public class DemoApplication {
    // ...
}
```

`@EnableScheduling`은 스케줄링 기능을 활성화하고, `@Scheduled`는 실제 실행할 메서드와 실행 시점을 지정한다.

```java
@Scheduled(cron = "0/5 * * * * *")
public void scheduledWithFixedDelay() {
    log.info("scheduled task");
}
```

위 Cron 표현식은 초 단위 기준으로 5초마다 실행된다. 메서드 이름은 `scheduledWithFixedDelay()`이지만, 실제 실행 주기는 `cron` 속성으로 결정된다. 따라서 이 예제는 fixed delay가 아니라 Cron 방식으로 예약된 작업이다.

## 정리

- **Lombok**: 반복적인 Java 코드를 어노테이션으로 간단하게 작성하도록 돕는 라이브러리
- **@Data**: Getter, Setter, `toString()`, `equals()`, `hashCode()` 등을 생성
- **@Builder**: Builder 패턴으로 객체 생성
- **@EqualsAndHashCode**: 객체 동등성과 해시 코드 생성
- **@Slf4j**: SLF4J Logger 필드를 생성
- **@Scheduled**: Spring에서 정해진 일정에 따라 메서드 실행