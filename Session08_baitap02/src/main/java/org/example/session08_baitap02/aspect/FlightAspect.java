package org.example.session08_baitap02.aspect;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.example.session08_baitap02.model.entity.ErrorLog;
import org.example.session08_baitap02.model.entity.Flight;
import org.example.session08_baitap02.model.entity.Ticket;
import org.example.session08_baitap02.respository.ErrorLogRepository;
import org.example.session08_baitap02.respository.FlightRepository;
import org.example.session08_baitap02.respository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class FlightAspect {

    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;
    private final ErrorLogRepository errorLogRepository;

    @Around("execution(* org.example.session08_baitap02.service.BookingService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length >= 2 && args[1] instanceof String) {
            String rawName = (String) args[1];
            if (rawName != null) {
                String cleanName = rawName.trim().toUpperCase();
                System.out.println("[AOP SANITIZATION] Đã chuẩn hóa tên hành khách: '" + rawName + "' -> '" + cleanName + "'");
                args[1] = cleanName;
            }
        }
        return joinPoint.proceed(args);
    }
    @Before("execution(* org.example.session08_baitap02.service.BookingService.cancelTicket(..)) && args(ticketId)")
    public void enforceCancelPolicy(Long ticketId) {
        System.out.println("[AOP POLICY] Kiểm tra điều kiện thời gian hủy vé cho vé ID: " + ticketId);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy vé máy bay có ID: " + ticketId));

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy chuyến bay liên kết với vé này"));

        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(now, flight.getDepartureTime());
        long hoursLeft = duration.toHours();

        if (hoursLeft < 24) {
            System.err.println("[AOP POLICY CHẶN] Từ chối hủy vé! Thời gian còn lại tới giờ bay chỉ còn: " + hoursLeft + " giờ (Yêu cầu > 24 giờ).");
            throw new RuntimeException("Hủy vé thất bại: Không được phép hủy vé sát giờ bay (Thời gian tới giờ khởi hành phải lớn hơn 24 giờ)!");
        }

        System.out.println("[AOP POLICY] Điều kiện hợp lệ! Thời gian còn lại đến lúc bay: " + hoursLeft + " giờ.");
    }

    @AfterThrowing(pointcut = "execution(* org.example.session08_baitap02.service.BookingService.*(..))", throwing = "ex")
    public void logFailureToDatabase(JoinPoint joinPoint, Exception ex) {
        String methodName = joinPoint.getSignature().getName();
        System.err.println("[AOP ERROR CATCH] Phát hiện lỗi tại hàm '" + methodName + "'. Tiến hành lưu ErrorLog ngầm...");

        ErrorLog errorLog = new ErrorLog();
        errorLog.setTimestamp(LocalDateTime.now());
        errorLog.setMethodName(methodName);
        errorLog.setExceptionMessage(ex.getMessage());

        errorLogRepository.save(errorLog);
        System.out.println("[AOP ERROR SAVED TO DB]: Lưu lỗi '" + ex.getMessage() + "' thành công.");
    }
}