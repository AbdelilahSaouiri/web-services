package net.ensah.webservices.exception;

import graphql.ErrorClassification;
import graphql.GraphQLError;
import graphql.language.SourceLocation;
import graphql.ErrorType;
import org.springframework.stereotype.Component;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import graphql.schema.DataFetchingEnvironment;

import java.util.*;

/**
 * Resolver qui transforme les exceptions de validation en GraphQLError structuré.
 */
@Component
public class GraphQlException extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {

        // 1) ConstraintViolationException (Jakarta Validation)
        if (ex instanceof ConstraintViolationException cve) {
            List<Map<String, String>> fieldErrors = new ArrayList<>();
            for (ConstraintViolation<?> violation : cve.getConstraintViolations()) {
                String path = violation.getPropertyPath().toString(); // ex: saveNewCustomer.requestDto.email
                String field = extractFieldName(path);
                Map<String, String> fe = new HashMap<>();
                fe.put("field", field);
                fe.put("message", violation.getMessage());
                fieldErrors.add(fe);
            }
            return buildValidationError("Validation failed", fieldErrors);
        }

        // 2) MethodArgumentNotValidException (binding errors -> @Valid on objects)
        if (ex instanceof MethodArgumentNotValidException manv) {
            List<Map<String, String>> fieldErrors = new ArrayList<>();
            for (FieldError fe : manv.getBindingResult().getFieldErrors()) {
                Map<String, String> m = new HashMap<>();
                m.put("field", fe.getField());     // nom du champ
                m.put("message", fe.getDefaultMessage());
                fieldErrors.add(m);
            }
            return buildValidationError("Validation failed", fieldErrors);
        }

        // 3) fallback : renvoyer message simple
        return new GraphQLError() {
            @Override
            public String getMessage() {
                return ex.getMessage();
            }

            @Override
            public List<SourceLocation> getLocations() {
                return List.of();
            }

            @Override
            public ErrorClassification getErrorType() {
                return ErrorType.DataFetchingException;
            }

            @Override
            public Map<String, Object> getExtensions() {
                return Map.of("exception", ex.getClass().getSimpleName());
            }
        };
    }

    // Construit un GraphQLError contenant la liste des erreurs de champs dans "extensions"
    private GraphQLError buildValidationError(String message, List<Map<String, String>> fieldErrors) {
        return new GraphQLError() {
            @Override
            public String getMessage() {
                return message;
            }

            @Override
            public List<SourceLocation> getLocations() {
                return List.of();
            }

            @Override
            public ErrorClassification getErrorType() {
                return ErrorType.ValidationError;
            }

            @Override
            public Map<String, Object> getExtensions() {
                return Map.of("fieldErrors", fieldErrors);
            }
        };
    }

    // Extrait le nom du champ depuis un path comme "saveNewCustomer.requestDto.email"
    private String extractFieldName(String path) {
        if (path == null || path.isEmpty()) return path;
        String[] parts = path.split("\\.");
        return parts[parts.length - 1];
    }
}
