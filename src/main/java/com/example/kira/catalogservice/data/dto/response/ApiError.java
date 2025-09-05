package com.example.kira.catalogservice.data.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * API error response
 */

@Data
@AllArgsConstructor
@Builder
@Schema(description = "API error response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    @Schema(description = "HTTP status code", example = "404")
    private int httpStatus;

    @Schema(description = "Application error code", example = "CAT_ERR_404")
    private String errorCode;

    @Schema(description = "Error type", example = "Not Found")
    private String error;

    @Schema(description = "Detailed error message or validation errors")
    private Object message;
}
