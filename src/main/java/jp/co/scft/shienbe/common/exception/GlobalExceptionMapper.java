package jp.co.scft.shienbe.common.exception;

import jakarta.ws.rs.NotFoundException;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Global exception mapper for all exceptions.
 * Converts exceptions to standardized API responses.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        // Log the exception for debugging
        System.out
                .println("Exception caught: " + exception.getClass().getSimpleName() + " - " + exception.getMessage());

        // Handle all BusinessException subclasses (ValidationException,
        // AuthenticationException, etc.)
        if (exception instanceof BusinessException) {
            BusinessException businessException = (BusinessException) exception;
            ApiResponse<Object> errorResponse = ApiResponse.error(
                    businessException.getStatusCode(),
                    businessException.getMessage());
            return Response.status(businessException.getStatusCode())
                    .entity(errorResponse)
                    .build();
        }

        // Handle Jackson deserialization errors that wrap our BusinessExceptions
        if (exception instanceof WebApplicationException) {
            System.out.println("Handling WebApplicationException");
            WebApplicationException webEx = (WebApplicationException) exception;
            Throwable rootCause = findBusinessExceptionInCauseChain(webEx);
            if (rootCause instanceof BusinessException) {
                BusinessException businessException = (BusinessException) rootCause;
                ApiResponse<Object> errorResponse = ApiResponse.error(
                        businessException.getStatusCode(),
                        businessException.getMessage());
                return Response.status(businessException.getStatusCode())
                        .entity(errorResponse)
                        .build();
            }

            // Handle plain WebApplicationException (e.g., 400 Bad Request)
            int status = webEx.getResponse() != null ? webEx.getResponse().getStatus() : 500;
            ApiResponse<Object> errorResponse = ApiResponse.error(status, webEx.getMessage());
            return Response.status(status).entity(errorResponse).build();
        }

        if (exception instanceof NotFoundException) {
            ApiResponse<Object> errorResponse = ApiResponse.error(404, "Not found");
            return Response.status(404).entity(errorResponse).build();
        }
        // Handle all other unexpected exceptions
        ApiResponse<Object> errorResponse = ApiResponse.error(500, "Internal server error occurred");
        return Response.status(500).entity(errorResponse).build();
    }

    /**
     * Recursively searches the exception cause chain for a BusinessException
     */
    private Throwable findBusinessExceptionInCauseChain(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof BusinessException) {
                return current;
            }
            current = current.getCause();
        }
        return null;
    }
}