package ru.practicum.moviehub.api;

import java.time.Year;
import java.util.List;

public class ErrorResponse {
    // Заголовки ошибок
    public static final String VALIDATION_ERROR = "Ошибка валидации";
    public static final String INVALID_JSON_ERROR = "Некорректный JSON";
    public static final String UNSUPPORTED_MEDIA_TYPE_ERROR = "Неподдерживаемый тип данных";
    public static final String MOVIE_NOT_FOUND_ERROR = "Фильм не найден";
    public static final String INVALID_ID_ERROR = "Некорректный ID";
    public static final String INVALID_YEAR_PARAM_ERROR = "Некорректный параметр запроса 'year'";
    public static final String METHOD_NOT_ALLOWED_ERROR = "Метод не поддерживается";

    // Детали валидации
    public static final String EMPTY_TITLE_DETAIL = "название не должно быть пустым";
    public static final String LONG_TITLE_DETAIL = "длина названия не должна превышать 100 символов";
    private static final String INVALID_YEAR_DETAIL_TEMPLATE = "год должен быть между 1888 и %d";

    private final String error;
    private final List<String> details;

    // Конструктор без деталей
    public ErrorResponse(String error) {
        this.error = error;
        this.details = null;
    }

    // Конструктор с деталями
    public ErrorResponse(String error, List<String> details) {
        this.error = error;
        this.details = (details == null || details.isEmpty()) ? null : List.copyOf(details);
    }

    public String getError() {
        return error;
    }

    public List<String> getDetails() {
        return details;
    }

    /** 422 Unprocessable Entity **/
    public static ErrorResponse validation(List<String> details) {
        return new ErrorResponse(VALIDATION_ERROR, details);
    }

    /** 400 Bad Request **/
    public static ErrorResponse invalidJson() {
        return new ErrorResponse(INVALID_JSON_ERROR);
    }

    /** 400 Bad Request (id в пути не является числом) **/
    public static ErrorResponse invalidId() {
        return new ErrorResponse(INVALID_ID_ERROR);
    }

    /** 400 Bad Request (параметр year не является числом) */
    public static ErrorResponse invalidYearParam() {
        return new ErrorResponse(INVALID_YEAR_PARAM_ERROR);
    }

    /** 404 Not Found (фильм с таким id не существует) **/
    public static ErrorResponse movieNotFound() {
        return new ErrorResponse(MOVIE_NOT_FOUND_ERROR);
    }

    /** 405 Method Not Allowed (хэндлера на такой метод нету) **/
    public static ErrorResponse methodNotAllowed() {
        return new ErrorResponse(METHOD_NOT_ALLOWED_ERROR);
    }

    /** 415 Unsupported Media Type (Content-Type не application/json) **/
    public static ErrorResponse unsupportedMediaType() {
        return new ErrorResponse(UNSUPPORTED_MEDIA_TYPE_ERROR);
    }

    // Хелпер для динамического текста ошибки года
    public static String invalidYearDetail() {
        int maxYear = Year.now().getValue() + 1;
        return String.format(INVALID_YEAR_DETAIL_TEMPLATE, maxYear);
    }
}