package com.seatup.payment.service;

import com.seatup.common.exception.BusinessException;
import com.seatup.payment.entity.Payment;
import com.seatup.payment.enums.PaymentStatus;
import com.seatup.payment.repository.PaymentRepository;
import com.seatup.reservation.entity.Reservation;
import com.seatup.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentCancelService {

    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public void complete(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException("예매 내역이 존재하지 않습니다."));
        if (reservation.isCancelled()) return;

        Payment payment = paymentRepository.findByReservationIdAndStatus(reservationId, PaymentStatus.SUCCESS)
                .orElseThrow(() -> new BusinessException("결제 정보를 찾을 수 없습니다."));

        payment.cancel();
        reservation.cancel();
        reservation.getSeatGrade().increaseRemainQuantity(reservation.getQuantity());
    }
}
