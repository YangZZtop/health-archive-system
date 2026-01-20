package com.health.security;

import com.health.entity.Admin;
import com.health.entity.Doctor;
import com.health.mapper.AdminMapper;
import com.health.mapper.DoctorMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    private final AdminMapper adminMapper;
    private final DoctorMapper doctorMapper;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            if (jwtUtil.validateToken(token)) {
                Claims claims = jwtUtil.parseToken(token);
                Long userId = claims.get("userId", Long.class);
                String userType = claims.get("userType", String.class);
                String name = claims.get("name", String.class);
                
                // 构建用户上下文
                UserContext context = new UserContext();
                context.setUserId(userId);
                context.setUserType(userType);
                context.setName(name);
                
                // 根据用户类型加载额外信息
                if ("admin".equals(userType)) {
                    Admin admin = adminMapper.selectById(userId);
                    if (admin != null) {
                        context.setRegionId(admin.getRegionId());
                    }
                } else if ("doctor".equals(userType)) {
                    Doctor doctor = doctorMapper.selectById(userId);
                    if (doctor != null) {
                        context.setCommunityId(doctor.getCommunityId());
                        context.setDistrictIds(doctor.getDistrictIds());
                    }
                }
                
                UserContext.set(context);
                
                // 设置 Spring Security 认证
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        userId, null, 
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + userType.toUpperCase()))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
