package brews.app.presentation.rest.exceptionhandler;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ErrorDetails is a data transfer object (DTO) that encapsulates the details of an error response.
 * It includes a timestamp indicating when the error occurred, a brief error message, and a list of detailed messages.
 */
@Data
@AllArgsConstructor
public class ErrorDetails {
    private LocalDateTime timestamp;
    private String error;
    private List<String> messages;

}
