package com.project.demo.service;

import com.project.demo.dto.request.RegisterRequest;
import com.project.demo.model.User;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class RegistrationService {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationService.class);

    private final UserService userService;

    public RegistrationService(UserService userService) {
        this.userService = userService;
    }

    /**
     * CircuitBreaker is applied here. If failures exceed threshold, this method will be short-circuited
     * and registerFallback(...) will be invoked instead.
     */
    @CircuitBreaker(name = "registerService", fallbackMethod = "registerFallback")
    public String doRegister(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        return userService.register(user);
    }

    /**
     * Fallback signature must be (original-args..., Throwable) and return same type as original method.
     */
    public String registerFallback(RegisterRequest request, Throwable ex) {
        String username = request != null ? request.getUsername() : "unknown";
        logger.error("RegistrationService fallback for user: {}. Reason: {}", username, ex == null ? "null" : ex.toString(), ex);

        // return a friendly message; controller will use this String as the message
        return "Registration service is temporarily unavailable. Please try again later.";
    }
}
