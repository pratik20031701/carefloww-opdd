package com.careflow.opd.exception;

import com.careflow.opd.dto.CreatePatientRequest;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void mapsMissingResourceToNotFoundResponse() {
        var response = handler.handleNotFound(new ResourceNotFoundException("Patient not found."));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Patient not found.", response.getBody().get("message"));
    }

    @Test
    void mapsConflictToConflictResponse() {
        var response = handler.handleConflict(new ConflictException("Duplicate consultation."));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Duplicate consultation.", response.getBody().get("message"));
    }

    @Test
    void mapsValidationErrorsToBadRequestResponse() throws NoSuchMethodException {
        var request = new CreatePatientRequest("", "Female", 35, "555-0101");
        var bindingResult = new BeanPropertyBindingResult(request, "request");
        bindingResult.addError(new FieldError("request", "name", "must not be blank"));
        var method = ApiExceptionHandlerTest.class.getDeclaredMethod("request", CreatePatientRequest.class);
        var exception = new MethodArgumentNotValidException(new MethodParameter(method, 0), bindingResult);

        var response = handler.handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Please check the submitted information.", response.getBody().get("message"));
        assertEquals("must not be blank", ((java.util.Map<?, ?>) response.getBody().get("errors")).get("name"));
    }

    private void request(CreatePatientRequest request) {
    }
}
