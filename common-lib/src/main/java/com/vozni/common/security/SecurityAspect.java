package com.vozni.common.security;

import com.vozni.common.security.exception.ForbiddenException;
import com.vozni.common.security.exception.UnauthorizedException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Set;

@Aspect
@Component
public class SecurityAspect {

    @Around("@annotation(requireRole)")
    public Object checkRole(ProceedingJoinPoint joinPoint, RequireRole requireRole) throws Throwable {
        UserInfo userInfo = UserContext.get();
        if (userInfo == null) {
            throw new UnauthorizedException();
        }
        boolean hasRole = Arrays.stream(requireRole.value())
                .anyMatch(r -> userInfo.roles().contains(r));
        if (hasRole) {
            return joinPoint.proceed();
        }
        throw new ForbiddenException();
    }

    @Around("@annotation(requireOwnership)")
    public Object checkOwnership(ProceedingJoinPoint joinPoint, RequireOwnership requireOwnership) throws Throwable{
        UserInfo userInfo = UserContext.get();
        if (userInfo==null){
            throw new UnauthorizedException();
        }

        Object proceed = joinPoint.proceed();

        return proceed;

    }

/*

    @Around("@annotation(requireRole)")
    public Object checkRole(ProceedingJoinPoint pjp, RequireRole requireRole) throws Throwable {
        System.out.println("required role");
        return Mono.deferContextual(ctx -> {
            RequestContext rc = ctx.get("requestContext");
            Set<String> userRoles = rc.roles();

            System.out.println(rc.roles);

            boolean allowed = Arrays.stream(requireRole.value())
                    .anyMatch(userRoles::contains);

            if (!allowed) return Mono.error(new RuntimeException("Access Denied"));

            try {
                return (Mono<?>) pjp.proceed();
            } catch (Throwable e) {
                return Mono.error(e);
            }
        });
    }

    @Around("@annotation(requireOwnership)")
    public Object checkOwnership(ProceedingJoinPoint pjp, RequireOwnership requireOwnership) throws Throwable {
        System.out.println("required owner");
        Object[] args = pjp.getArgs();
        String targetId = args.length > 0 ? args[0].toString() : null;

        return Mono.deferContextual(ctx -> {
            RequestContext rc = ctx.get("requestContext");
            if (!rc.userId().equals(targetId) && !rc.roles().contains("ADMIN")) {
                return Mono.error(new RuntimeException("Access Denied"));
            }
            try {
                return (Mono<?>) pjp.proceed();
            } catch (Throwable e) {
                return Mono.error(e);
            }
        });
    }

*/

    public record RequestContext(String userId, Set<String> roles) {}
}

