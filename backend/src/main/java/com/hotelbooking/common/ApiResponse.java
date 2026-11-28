package com.hotelbooking.common;

import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.hotelbooking.DTO.ApiMeta;
import com.hotelbooking.DTO.ApiResponseSuccess;
import com.hotelbooking.common.annotations.Pagination;
import com.hotelbooking.common.annotations.ResponseMessage;

@RestControllerAdvice
public class ApiResponse implements ResponseBodyAdvice<Object> {

    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body,
            MethodParameter returnType, MediaType arg2,
            Class<? extends HttpMessageConverter<?>> arg3,
            ServerHttpRequest arg4, ServerHttpResponse arg5) {
        if (body instanceof ApiResponse) {
            return body;
        }

        var annotation = returnType.getMethodAnnotation(ResponseMessage.class);
        var pagination = returnType.getMethodAnnotation(Pagination.class);

        String message = annotation != null ? annotation.value() : "Success";

        if (pagination != null) {
            if (body instanceof Page) {
                Page<?> page = (Page<?>) body;

                return ApiResponseSuccess.builder().message(message)
                        .data(page.getContent())
                        .meta(ApiMeta.builder()
                                .totalData(page.getTotalElements())
                                .totalPage(page.getTotalPages())
                                .page(page.getNumber() + 1)
                                .limit(page.getSize()).hasNext(page.hasNext())
                                .hasPrevious(page.hasPrevious()).build())
                        .build();
            }

        }

        if (body == null) {
            return ApiResponseSuccess.builder().message(message).build();
        }

        return ApiResponseSuccess.builder().message(message).data(body).build();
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
