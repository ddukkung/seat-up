package com.seatup.reservation.service;

import com.seatup.reservation.entity.Reservation;
import com.seatup.reservation.enums.ReservationStatus;
import com.seatup.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationExpireService {
    private final ReservationRepository reservationRepository;

    @Transactional
    public void expire(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow();
        if (reservation.getStatus() != ReservationStatus.PENDING) return;
        reservation.expire();
    }
}
