package refactoring;
package com.example.ticketing.service;

import com.example.ticketing.domain.*;
import com.example.ticketing.event.EventPublisher;
import com.example.ticketing.event.TicketBookedEvent;
import com.example.ticketing.payment.PaymentService;
import com.example.ticketing.pricing.SeatPricingStrategy;
import com.example.ticketing.pricing.SeatPricingStrategyFactory;
import com.example.ticketing.promotion.*;
import com.example.ticketing.validation.BookingValidationChain;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class TicketingService {
    private final BookingValidationChain validationChain;
    private final SeatPricingStrategyFactory pricingFactory;
    private final PromotionStrategyFactory promotionFactory;
    private final PromotionRepository promotionRepository;
    private final PaymentService paymentService;
    private final EventPublisher eventPublisher;

    public TicketingService(
            BookingValidationChain validationChain,
            SeatPricingStrategyFactory pricingFactory,
            PromotionStrategyFactory promotionFactory,
            PromotionRepository promotionRepository,
            PaymentService paymentService,
            EventPublisher eventPublisher) {
        this.validationChain = validationChain;
        this.pricingFactory = pricingFactory;
        this.promotionFactory = promotionFactory;
        this.promotionRepository = promotionRepository;
        this.paymentService = paymentService;
        this.eventPublisher = eventPublisher;
    }

    public Booking bookTicket(BookingRequest request, User user, Showtime showtime) {
        // 1. Kiểm tra đầu vào bằng cơ chế chuỗi validator (Chain of Responsibility)
        validationChain.validateAll(request);

        // 2. Tính tiền gốc của danh sách vé bằng Strategy của từng ghế ngồi
        double originalAmount = request.seats().stream()
                .mapToDouble(seat -> {
                    SeatPricingStrategy strategy = pricingFactory.getStrategy(seat.type());
                    return strategy.calculatePrice(showtime.basePrice());
                })
                .sum();

        // 3. Đọc khuyến mãi từ Cấu hình/DB (Không hardcode mã coupon)
        Promotion promotion = promotionRepository.findByCode(request.promoCode())
                .orElse(new Promotion("NONE", DiscountType.NONE, 0.0));

        // Áp dụng Strategy giảm giá tương ứng với loại khuyến mãi
        PromotionStrategy promotionStrategy = promotionFactory.getStrategy(promotion.discountType());
        double finalAmount = promotionStrategy.applyDiscount(originalAmount, promotion.discountValue());
        double discountAmount = originalAmount - finalAmount;

        // 4. Thực hiện thanh toán tiền cuối cùng qua Cổng thanh toán được chỉ định
        paymentService.processPayment(finalAmount, request.paymentMethod());

        // 5. Khởi tạo đối tượng hóa đơn
        Booking booking = new Booking(
                UUID.randomUUID().toString(),
                user,
                request.seats(),
                originalAmount,
                discountAmount,
                finalAmount,
                request.paymentMethod(),
                "SUCCESS"
        );

        // 6. Gửi sự kiện đặt vé để tích điểm và gửi thông báo (Observer Pattern)
        eventPublisher.publish(new TicketBookedEvent(booking));

        return booking;
    }
}
