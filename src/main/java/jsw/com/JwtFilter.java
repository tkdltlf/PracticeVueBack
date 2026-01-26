package jsw.com;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.io.IOException;


@RequiredArgsConstructor
public class JwtFilter implements Filter {

    private final JwtUtil jwtUtil;


    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String url = httpRequest.getRequestURI();

        if (url == null
                || url.equals("/")
                || url.isEmpty()
                || !url.startsWith("/api")) {

            filterChain.doFilter(request, response);
            return;
        }

        String jwt = extractToken(httpRequest);
        if (jwt == null) {
            // 토큰이 없는 경우 400을 반환합니다.
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "로그인이 필요합니다.");
            return;
        }

        Claims claims;
        try {
            claims = jwtUtil.extractClaims(jwt);
        } catch (Exception e) {
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "유효하지 않은 토큰입니다.");
            return;
        }

        if (claims == null) {
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "유효하지 않은 토큰입니다.");
            return;
        }

        httpRequest.setAttribute("userId", (claims.getSubject()));
        httpRequest.setAttribute("userRole", claims.get("userRole"));
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {

        // (2) HttpOnly 쿠키에서 access_token 읽기
        if (request.getCookies() == null) return null;

        for (jakarta.servlet.http.Cookie c : request.getCookies()) {
            if ("access_token".equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }
}
