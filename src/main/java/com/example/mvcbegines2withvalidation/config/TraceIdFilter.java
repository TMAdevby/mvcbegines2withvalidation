package com.example.mvcbegines2withvalidation.config; // Объявление пакета

import jakarta.servlet.FilterChain; // Импорт FilterChain для передачи запроса дальше
import jakarta.servlet.ServletException; // Импорт ServletException
import jakarta.servlet.http.HttpServletRequest; // Импорт HttpServletRequest
import jakarta.servlet.http.HttpServletResponse; // Импорт HttpServletResponse
import org.slf4j.MDC; // Импорт MDC для работы с контекстом потока
import org.springframework.stereotype.Component; // Импорт @Component для регистрации бина
import org.springframework.web.filter.OncePerRequestFilter; // Импорт базового класса фильтра

import java.io.IOException; // Импорт IOException
import java.util.UUID; // Импорт UUID для генерации уникальных идентификаторов

@Component // Аннотация говорит Spring автоматически зарегистрировать этот класс как бин
public class TraceIdFilter extends OncePerRequestFilter { // Наследуемся от OncePerRequestFilter

    // Константа для имени ключа в MDC (используется в logback-spring.xml как %X{traceId})
    private static final String TRACE_ID_KEY = "traceId";

    // Константа для имени HTTP-заголовка (клиент получит этот заголовок в ответе)
    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    // Этот метод вызывается Spring автоматически для КАЖДОГО HTTP-запроса
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // 1. Генерируем уникальный UUID для этого запроса
            // Формат: "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
            String traceId = UUID.randomUUID().toString();

            // 2. Кладем traceId в MDC текущего потока
            // Теперь все логи в этом потоке будут автоматически содержать этот traceId
            MDC.put(TRACE_ID_KEY, traceId);

            // 3. Добавляем traceId в заголовок HTTP-ответа
            // Клиент (браузер, Postman) сможет увидеть его и использовать для отладки
            response.setHeader(TRACE_ID_HEADER, traceId);

            // 4. Передаем управление дальше по цепочке фильтров и в контроллер
            // Здесь выполняются все контроллеры, сервисы, репозитории
            filterChain.doFilter(request, response);

        } finally {
            // 5. КРИТИЧЕСКИ ВАЖНО: очищаем MDC после завершения запроса
            // Если не очистить, traceId "прилипнет" к потоку из пула Tomcat
            // и попадет в логи СЛЕДУЮЩЕГО запроса, который будет использовать этот же поток
            MDC.clear();
        }
    }
}
