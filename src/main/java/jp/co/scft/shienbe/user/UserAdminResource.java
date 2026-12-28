package jp.co.scft.shienbe.user;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jp.co.scft.shienbe.romanization.service.RomanizationService;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * Utility endpoint for administrative tasks related to users
 */
@Path("/api/v1/admin/users")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Admin - Users", description = "Administrative operations for user management")
public class UserAdminResource {

    private static final Logger logger = Logger.getLogger(UserAdminResource.class);

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    RomanizationService romanizationService;

    /**
     * Regenerate romanized names for all users based on their name and native language
     * This is useful after adding the romanized_name column or for fixing existing data
     */
    @POST
    @Path("/regenerate-romanized-names")
    @Transactional
    @Operation(summary = "Regenerate romanized names",
            description = "Regenerate romanized names for all users based on their name and native language")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Romanized names regenerated successfully"),
            @APIResponse(responseCode = "500", description = "Internal server error")
    })
    public Response regenerateRomanizedNames() {
        logger.info("Starting romanized name regeneration for all users");

        try {
            List<User> allUsers = userRepository.findAll();
            int updatedCount = 0;
            int errorCount = 0;

            for (User user : allUsers) {
                try {
                    String fullName = user.getFullName();
                    String nativeLanguage = user.getNativeLanguage();

                    // Generate romanized name using the same logic as UserService
                    String romanizedName = romanizationService.romanize(fullName, nativeLanguage);

                    // Update user
                    user.setRomanizedName(romanizedName);
                    userRepository.update(user);

                    logger.infof("Updated user %d: %s -> %s (language: %s)",
                        user.getUserId(), fullName, romanizedName, nativeLanguage);
                    updatedCount++;
                } catch (Exception e) {
                    logger.errorf("Failed to update romanized name for user %d: %s",
                        user.getUserId(), e.getMessage());
                    errorCount++;
                }
            }

            String message = String.format(
                "Romanized name regeneration completed. Updated: %d users, Errors: %d",
                updatedCount, errorCount
            );

            logger.info(message);

            return Response.ok(ApiResponse.success(
                message,
                java.util.Map.of(
                    "totalUsers", allUsers.size(),
                    "updatedCount", updatedCount,
                    "errorCount", errorCount
                )
            )).build();

        } catch (Exception e) {
            logger.error("Failed to regenerate romanized names", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(ApiResponse.error(500, "Failed to regenerate romanized names: " + e.getMessage()))
                .build();
        }
    }
}

