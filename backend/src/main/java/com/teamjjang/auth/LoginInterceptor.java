package com.teamjjang.auth;

import com.teamjjang.common.ApiException;
import com.teamjjang.project.ProjectUserRepository;
import jakarta.servlet.http.*;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.*;

/** 로그인과 프로젝트 참여 여부를 한곳에서 검사한다. /api/projects/{...} 아래에 새 API를 추가해도 자동으로 적용된다. */
@Component
public class LoginInterceptor implements HandlerInterceptor {
    public static final String USER_ID = "loginUserId";
    public static final String TOKEN = "loginToken";
    private static final String BEARER = "Bearer ";
    private final AuthService auth;
    private final ProjectUserRepository projectUsers;
    public LoginInterceptor(AuthService auth, ProjectUserRepository projectUsers) {
        this.auth = auth; this.projectUsers = projectUsers;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (CorsUtils.isPreFlightRequest(request)) return true;
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        String token = header != null && header.startsWith(BEARER) ? header.substring(BEARER.length()) : "";
        Long userId = auth.findUserId(token).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."));
        request.setAttribute(USER_ID, userId);
        request.setAttribute(TOKEN, token);
        checkProject(request, userId);
        return true;
    }

    private void checkProject(HttpServletRequest request, Long userId) {
        String pattern = String.valueOf(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        if (!pattern.startsWith("/api/projects/{")) return;
        String name = pattern.substring("/api/projects/{".length(), pattern.indexOf('}'));
        var variables = (Map<?, ?>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        String value = String.valueOf(variables.get(name));
        // Spring은 0x1 같은 표기도 숫자로 바꾸므로, 검사한 번호와 실제로 쓰는 번호가 달라지지 않게 숫자만 받는다.
        long projectId;
        try {
            if (!value.matches("[0-9]+")) throw new NumberFormatException();
            projectId = Long.parseLong(value);
        } catch (NumberFormatException error) {
            throw ApiException.badRequest("프로젝트 번호가 올바르지 않습니다.");
        }
        // 참여하지 않은 프로젝트는 있는지도 알려 주지 않는다.
        if (!projectUsers.existsByProject_IdAndUserId(projectId, userId)) throw ApiException.notFound("프로젝트");
    }
}
