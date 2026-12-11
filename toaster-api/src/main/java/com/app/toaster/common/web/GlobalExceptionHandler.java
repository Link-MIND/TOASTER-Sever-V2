package com.app.toaster.common.web;

import com.app.toaster.common.error.BusinessException;
import com.app.toaster.common.error.CommonErrorCode;
import com.app.toaster.common.error.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 모든 에러는 RFC 9457 ProblemDetail 로 응답한다. 클라이언트는 {@code code} 로 분기한다.
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    ProblemDetail handleBusiness(BusinessException e) {
        ProblemDetail detail = problem(e.errorCode());
        e.properties().forEach(detail::setProperty);
        return detail;
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    ProblemDetail handleInvalidInput(Exception e) {
        return problem(CommonErrorCode.INVALID_INPUT);
    }

    /** 없는 경로 (스캐너, 없앤 레거시 기능 등). 서버 오류가 아니므로 500 으로 만들지 않는다 */
    @ExceptionHandler(NoResourceFoundException.class)
    ProblemDetail handleNotFound(NoResourceFoundException e) {
        return problem(CommonErrorCode.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ProblemDetail handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return problem(CommonErrorCode.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleConflict(DataIntegrityViolationException e) {
        return problem(CommonErrorCode.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception e) {
        log.error("Unhandled exception", e);
        return problem(CommonErrorCode.INTERNAL_ERROR);
    }

    private static ProblemDetail problem(ErrorCode code) {
        // access.log 에 에러 코드를 함께 남긴다
        RequestAttributes request = RequestContextHolder.getRequestAttributes();
        if (request != null) {
            request.setAttribute(AccessLogFilter.ERROR_CODE_ATTRIBUTE, code.name(), RequestAttributes.SCOPE_REQUEST);
        }
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(code.status()), code.message());
        detail.setProperty("code", code.name());
        return detail;
    }
}
