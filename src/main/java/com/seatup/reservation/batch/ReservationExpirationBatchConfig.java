package com.seatup.reservation.batch;

import com.seatup.reservation.repository.ReservationRepository;
import com.seatup.reservation.service.ReservationExpireService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ReservationExpirationBatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final ReservationRepository reservationRepository;
    private final ReservationExpireService reservationExpireService;

    @Bean
    public Job expireReservationJob() {
        return new JobBuilder("expireReservationJob", jobRepository)
                .start(expireReservationStep())
                .build();
    }

    @Bean
    public Step expireReservationStep() {
        return new StepBuilder("expireReservationStep", jobRepository)
                .<Long, Long>chunk(10, transactionManager)
                .reader(reservationItemReader())
                .writer(reservationItemWriter())
                .listener(new ReservationItemErrorListener())
                .build();
    }

    @Bean
    @StepScope
    public ItemReader<Long> reservationItemReader() {
        return new ListItemReader<>(reservationRepository.findExpiredReservationIds(LocalDateTime.now()));
    }

    @Bean
    public ItemWriter<Long> reservationItemWriter() {
        return chunk -> chunk.getItems().forEach(id -> {
            try {
                reservationExpireService.expire(id);
            } catch (ObjectOptimisticLockingFailureException e) {
                log.warn("만료 처리 충돌, 다음 배치에서 재처리 reservationId={}", id);
            }
        });
    }

}
