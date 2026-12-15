package com.hireflow.service;

import com.hireflow.dto.response.PagedResponse;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.entity.Job;
import com.hireflow.entity.Notification;
import com.hireflow.entity.SavedJob;
import com.hireflow.entity.User;
import com.hireflow.enums.JobStatus;
import com.hireflow.enums.NotificationType;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.JobRepository;
import com.hireflow.repository.NotificationRepository;
import com.hireflow.repository.SavedJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JobRepository jobRepository;
    private final SavedJobRepository savedJobRepository;

    @Transactional
    public void notifyUser(
            User recipient,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId) {
        Notification notification = Notification.builder()
                .user(recipient)
                .type(type)
                .title(title)
                .message(message)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .read(false)
                .build();
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public PagedResponse<RecruitmentResponses.NotificationItem> listMyNotifications(Long userId, Pageable pageable) {
        Page<Notification> page = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PagedResponse.from(page.map(RecruitmentResponses.NotificationItem::from));
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public RecruitmentResponses.NotificationItem markAsRead(Long userId, Long notificationId) {
        Notification n = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!n.isRead()) {
            n.setRead(true);
            n.setReadAt(Instant.now());
            n = notificationRepository.save(n);
        }
        return RecruitmentResponses.NotificationItem.from(n);
    }

    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllReadForUser(userId, Instant.now());
    }

    /**
     * Daily reminder at 09:00 for jobs closing within the next 3 days.
     */
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void notifyClosingJobs() {
        LocalDate today = LocalDate.now();
        LocalDate cutoff = today.plusDays(3);
        List<Job> closingJobs = jobRepository.findByStatusAndClosingDateBetween(JobStatus.OPEN, today, cutoff);
        for (Job job : closingJobs) {
            notifyUser(
                    job.getRecruiter().getUser(),
                    NotificationType.JOB_CLOSING_SOON,
                    "Job closing soon: " + job.getTitle(),
                    "Your job posting '" + job.getTitle() + "' closes on " + job.getClosingDate() + ".",
                    "Job",
                    job.getId()
            );
        }
    }
}
