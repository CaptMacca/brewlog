package brews.app.security.jwt;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JwtAuthEntryPoint class implements AuthenticationEntryPoint to handle unauthorized access attempts.
 * It is responsible for sending an HTTP 401 Unauthorized response when authentication fails.
 */
@Slf4j
@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {


    /**
     * Handles unauthorized access attempts by sending an HTTP 401 Unauthorized response.
     *
     * @param request The HttpServletRequest object
     * @param response The HttpServletResponse object
     * @param e The AuthenticationException that caused the failure
     * @throws IOException if an I/O error occurs during the response
     * @throws ServletException if a servlet error occurs during the response
     */
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException e)
            throws IOException, ServletException {

        log.error("Unauthorized error. Message - {}", e.getMessage());
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Error -> Unauthorized");
    }
}