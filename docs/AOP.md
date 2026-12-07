# Aspect-Oriented Programming Documentation

## 1. Overview

Aspect-Oriented Programming (AOP) separates cross-cutting
concerns from the main business logic.

The Course Registration System implements two Spring AOP
aspects in Grade Service.

The aspects provide method execution logging and
execution-time measurement.

## 2. Objectives

- Separate logging from business logic.
- Avoid repetitive logging code.
- Measure method execution performance.
- Improve maintainability.
- Provide runtime execution evidence.

## 3. Technologies

- Spring AOP
- AspectJ annotations
- SLF4J
- Spring Boot
- Java 25

Maven dependency:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aspectj</artifactId>
</dependency>
```

## 4. Aspect Locations

Package:

com.courseregistration.grade.aspect

Implemented classes:

- LoggingAspect.java
- ExecutionTimeAspect.java

## 5. Logging Aspect

Class:

LoggingAspect

Annotations:

- @Aspect
- @Component
- @Before

### Advice Type

Before Advice.

The advice executes before the matched business method.

### Pointcut

```java
execution(public *
    com.courseregistration.grade.service..*(..))
```

The pointcut matches public methods in the Grade Service
service package and its subpackages.

### Implementation Behavior

1. Intercept the matched method.
2. Retrieve the declaring class name.
3. Retrieve the method name.
4. Write an INFO-level log message.
5. Continue normal business method execution.

Example:

```text
[LOGGING AOP] Executing GradeService.updateGrade
```

### Purpose

The aspect provides visibility into service method
execution without adding logging statements to
every business method.

## 6. Execution Time Aspect

Class:

ExecutionTimeAspect

Annotations:

- @Aspect
- @Component
- @Around

### Advice Type

Around Advice.

The advice wraps the matched method execution.

### Pointcut

```java
execution(public *
    com.courseregistration.grade.service..*(..))
```

### Implementation Behavior

1. Record the start time using System.nanoTime().
2. Retrieve the class and method name.
3. Invoke the original method using proceed().
4. Record the end time in a finally block.
5. Calculate the elapsed duration.
6. Convert nanoseconds into milliseconds.
7. Write the execution duration to the log.

Example:

```text
[EXECUTION TIME AOP] GradeService.updateGrade took 37 ms
```

The finally block ensures timing is recorded when
the method succeeds or throws an exception.

## 7. AOP Concepts

| Concept | Project Implementation |
|---|---|
| Aspect | LoggingAspect, ExecutionTimeAspect |
| Advice | @Before, @Around |
| Join Point | Grade Service method execution |
| Pointcut | Public service-package methods |
| Target Object | GradeService |
| Proxy | Spring-generated AOP proxy |
| ProceedingJoinPoint | Around advice method execution |

## 8. Configuration

```properties
spring.aop.auto=true
spring.aop.proxy-target-class=true
```

Spring automatically configures proxy-based AOP.

The current configuration uses class-based proxies.

Calls must pass through the Spring proxy for advice
to execute.

Internal self-invocation does not automatically
trigger proxy-based advice.

The relative ordering of the two custom aspects
is not explicitly configured.

## 9. Automated Verification

GradeIntegrationTest includes:

shouldExecuteBothAspects

The test verifies:

- GradeService is an AOP proxy.
- An authenticated HTTP request succeeds.
- LoggingAspect writes its expected message.
- ExecutionTimeAspect writes its expected message.

The test passed as part of the 52 Grade Service tests.

## 10. Docker Runtime Verification

Command:

```cmd
docker logs --tail 200 grade-service 2>&1 | findstr /C:"[LOGGING AOP]" /C:"[EXECUTION TIME AOP]"
```

Verified on December 7, 2026.

### Actual Runtime Evidence

```text
[EXECUTION TIME AOP] GradeService.createGrade took 2697 ms

[LOGGING AOP] Executing GradeService.updateGrade
[EXECUTION TIME AOP] GradeService.updateGrade took 37 ms

[LOGGING AOP] Executing GradeService.getAllGrades
[EXECUTION TIME AOP] GradeService.getAllGrades took 54 ms

[LOGGING AOP] Executing GradeService.getMyGrades
[EXECUTION TIME AOP] GradeService.getMyGrades took 71 ms

[LOGGING AOP] Executing GradeService.deleteGrade
[EXECUTION TIME AOP] GradeService.deleteGrade took 26 ms
```

## 11. Recorded Execution Durations

| Method | Recorded Duration |
|---|---:|
| createGrade, first recorded call | 2697 ms |
| createGrade, later call | 75 ms |
| getGradeById | 50 ms |
| updateGrade | 37 ms |
| getAllGrades | 54 ms |
| getGradesByStudent | 14 ms |
| getGradesByCourse | 10 ms |
| getMyGrades | 71 ms |
| deleteGrade | 26 ms |

These values are individual observed executions,
not controlled benchmark averages.

Method durations may include database operations,
downstream HTTP requests and other processing.

## 12. Security and Privacy

The aspects do not log:

- JWT values.
- Passwords.
- Database credentials.
- Internal API keys.
- Method arguments.
- Student grade contents.

Only class names, method names and execution
durations are recorded.

## 13. Advantages

- Separation of concerns.
- Reduced code duplication.
- Centralized logging.
- Improved maintainability.
- Runtime performance visibility.
- Easier debugging.

## 14. Limitations

- The aspects currently target Grade Service only.
- Proxy-based self-invocation is not intercepted.
- Logging does not provide distributed tracing.
- Individual execution durations are not full
  system performance benchmarks.
- Aspect ordering is not explicitly configured.

## 15. Requirement Verification

| Requirement | Implementation | Status |
|---|---|---|
| At least two aspects | LoggingAspect and ExecutionTimeAspect | Implemented |
| Around advice | ExecutionTimeAspect | Verified |
| Additional advice type | LoggingAspect @Before | Verified |
| Pointcut documentation | Public Grade Service methods | Documented |
| Automated testing | GradeIntegrationTest | Passed |
| Runtime evidence | Docker service logs | Verified |

## 16. Conclusion

The project implements two distinct AOP aspects
using Spring AOP and AspectJ annotations.

Both aspects were verified through automated integration
testing and actual Docker runtime execution.
