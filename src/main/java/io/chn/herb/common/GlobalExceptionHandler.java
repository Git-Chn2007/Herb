package io.chn.herb.common;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 匹配业务异常
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常 code={} msg={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    // 匹配请求体参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleInvalidArgument(MethodArgumentNotValidException e) {
        // 获取参数校验中的第一个错误
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(this::formatFieldError)
                .orElse(StatusCode.PARAM_ERROR.getMessage());
        log.warn("参数校验失败：{}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.error(StatusCode.PARAM_ERROR.getCode(), message));
    }

    // 匹配路径参校验异常
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .findFirst()
                .map(ConstraintViolation::getMessage)
                .orElse(StatusCode.PARAM_ERROR.getMessage());
        log.warn("路径参数校验失败：{}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.error(StatusCode.PARAM_ERROR.getCode(), message));
    }

    // 匹配表单参数校验异常
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(this::formatFieldError)
                .orElse(StatusCode.PARAM_ERROR.getMessage());
        log.warn("表单参数错误：{}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.error(StatusCode.PARAM_ERROR.getCode(), message));
    }

    // 匹配http请求格式异常
    @ExceptionHandler({HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MissingRequestHeaderException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Result<Void>> handleBadRequest(Exception e) {
        String message = StatusCode.PARAM_ERROR.getMessage();
       if (e instanceof HttpMessageNotReadableException) {
           message = "请求体格式错误，请检查json格式";
       } else if (e instanceof MissingServletRequestParameterException ex) {
           message = "请求参数缺失，请检查请求参数" + ex.getParameterName();
       } else if (e instanceof MissingRequestHeaderException ex) {
           message = "请求头缺失，请检查请求头" + ex.getHeaderName();
       } else if (e instanceof MethodArgumentTypeMismatchException ex) {
           message = "请求参数类型错误，请检查请求参数" + ex.getName();
       }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.error(StatusCode.PARAM_ERROR.getCode(), message));
    }

    // 匹配请求媒体类型不支持异常
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        log.warn("请求 Content-Type 不支持：{}",e.getContentType());
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(Result.error(StatusCode.PARAM_ERROR.getCode(), "不支持的 Content-Type 类型"));
    }

    // 匹配前端请求路径异常
    @ExceptionHandler({NoHandlerFoundException.class,
            HttpRequestMethodNotSupportedException.class})
    public ResponseEntity<Result<Void>> handleNotFound(Exception e) {
        log.warn("接口不存在：{}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Result.error(StatusCode.NOT_FOUND.getCode(), "接口不存在"));
    }

    // 匹配其他异常
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<Result<Void>> handleUnknownException(Throwable e) {
        // 打印堆栈信息
        log.error("未知异常：", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(StatusCode.SYSTEM_ERROR.getCode(), StatusCode.SYSTEM_ERROR.getMessage()));
    }

    // 格式化字段错误
    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }


}