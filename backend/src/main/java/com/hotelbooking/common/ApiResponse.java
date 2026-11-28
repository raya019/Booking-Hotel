package com.hotelbooking.common;

import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.hotelbooking.DTO.ApiMeta;
import com.hotelbooking.DTO.ApiResponseError;
import com.hotelbooking.DTO.ApiResponseSuccess;
import com.hotelbooking.common.annotations.Pagination;
import com.hotelbooking.common.annotations.ResponseMessage;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
@RestControllerAdvice
public class ApiResponse implements ResponseBodyAdvice<Object> {

    private final ObjectMapper objectMapper;

    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body,
            MethodParameter returnType, MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof ApiResponseSuccess<?>
                || body instanceof ApiResponseError<?>) {
            return body;
        }

        var annotation = returnType.getMethodAnnotation(ResponseMessage.class);
        var pagination = returnType.getMethodAnnotation(Pagination.class);

        String message = annotation != null ? annotation.value() : "Success";

        Object wrapped;
        if (pagination != null && body instanceof Page<?> page) {
            wrapped = ApiResponseSuccess.builder().message(message)
                    .data(page.getContent())
                    .meta(ApiMeta.builder().totalData(page.getTotalElements())
                            .totalPage(page.getTotalPages())
                            .page(page.getNumber() + 1).limit(page.getSize())
                            .hasNext(page.hasNext())
                            .hasPrevious(page.hasPrevious()).build())
                    .build();
        } else if (body == null) {
            wrapped = ApiResponseSuccess.builder().message(message).build();
        } else {
            wrapped = ApiResponseSuccess.builder().message(message).data(body)
                    .build();
        }

        if (StringHttpMessageConverter.class
                .isAssignableFrom(selectedConverterType)) {
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return objectMapper.writeValueAsString(wrapped);
        }

        return wrapped;
    }

    @Override
    public boolean supports(MethodParameter returnType,
            Class<? extends HttpMessageConverter<?>> converterType) {
        Class<?> paramType = returnType.getParameterType();

        if (ResponseEntity.class.isAssignableFrom(paramType)) {
            return false;
        }

        return true;
    }

}
