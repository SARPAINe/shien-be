package jp.co.scft.shienbe.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
//import java.util.Optional;

@Provider
@Priority(Priorities.AUTHENTICATION)
@ApplicationScoped
public class JwtAuthFilter implements ContainerRequestFilter {

    @ConfigProperty(name = "jp.co.scft.shienbe.jwt.secret")
    String secret;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {

        // 1️⃣ Define public (unprotected) routes
        String path = requestContext.getUriInfo().getPath();
        String method = requestContext.getMethod();

        // Skip authentication for these public endpoints
        if (isPublicEndpoint(path, method)) {
            return;
        }

        // 2️⃣ Read Authorization header
        String authHeader = requestContext.getHeaderString("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            abort(requestContext, "Missing or invalid Authorization header");
            return;
        }

        // Extract token from "Bearer <token>"
        String token = authHeader.substring(7);

        // 3️⃣ Verify token
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            JWTVerifier verifier = JWT.require(algorithm).build();
            DecodedJWT jwt = verifier.verify(token);

            Long userId = jwt.getClaim("user_id").asLong();
            if (userId == null) {
                abort(requestContext, "Invalid token: missing user_id");
                return;
            }

            // Store user_id in request context for later use
            requestContext.setProperty("user_id", userId);

        } catch (Exception e) {
            abort(requestContext, "Unauthorized: invalid or expired token");
        }
    }

    /**
     * Determines if an endpoint should be publicly accessible (no authentication required)
     * 
     * Public endpoints:
     * - POST /api/v1/auth/login (user login)
     * - POST /api/v1/users (user registration/creation)
     * - POST /api/v1/auth/refresh (refresh access token)
     * - POST /api/v1/s3/presigned-upload-url (S3 upload URL for registration)
     * 
     * All other routes under /api/v1/users/* and /api/v1/auth/* are protected
     */
    private boolean isPublicEndpoint(String path, String method) {
        // Login endpoint (POST only)
        if ("POST".equals(method) && path.equals("/api/v1/auth/login")) {
            return true;
        }

        // User registration endpoint (POST only)
        if ("POST".equals(method) && path.equals("/api/v1/users")) {
            return true;
        }

        // Refresh token endpoint (POST only)
        if ("POST".equals(method) && path.equals("/api/v1/auth/refresh")) {
            return true;
        }

        // S3 presigned upload URL endpoint for registration (POST only)
        if ("POST".equals(method) && path.equals("/api/v1/s3/presigned-upload-url")) {
            return true;
        }

        // All other routes require authentication
        return false;
    }

    private void abort(ContainerRequestContext ctx, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", "error");
        body.put("statusCode", 401);
        body.put("message", message);
        body.put("data", null);

        ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .entity(body)
                .build());
    }
}


