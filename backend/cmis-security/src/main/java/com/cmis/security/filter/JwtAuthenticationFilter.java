package com.cmis.security.filter;

import com.cmis.common.api.ErrorCode;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;
import com.cmis.security.SecurityProperties;
import com.cmis.security.jwt.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT 鉴权过滤器：每个请求解析 Authorization Header，注入 SecurityContext。
 * 无 Token / Token 非法 / 过期：不抛异常，放行到下游由 SecurityConfig 决定是否 401。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final SecurityProperties props;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(props.getHeader());
        if (header == null || !header.startsWith(props.getTokenPrefix())) {
            chain.doFilter(request, response);
            return;
        }
        String token = header.substring(props.getTokenPrefix().length()).trim();
        try {
            Claims claims = tokenProvider.parse(token);
            String username = tokenProvider.getUsername(claims);
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) claims.getOrDefault("roles", List.of());

            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .collect(Collectors.toList());

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (BusinessException ex) {
            // Token 无效 / 过期：直接返回 401 JSON，不走下游 Controller
            log.debug("JWT 校验失败 [{}]: {}", request.getRequestURI(), ex.getMessage());
            writeUnauthorized(response, ex.getCode(), ex.getMessage());
            return;
        }
        chain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        Result<Void> body = Result.fail(code == 0 ? ErrorCode.UNAUTHORIZED.getCode() : code, message);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}