package com.company.assetdemo.service;

import com.company.assetdemo.entity.RequestPriority;
import com.company.assetdemo.entity.RequestStatus;
import com.company.assetdemo.entity.ServiceRequest;
import io.jmix.core.DataManager;
import io.jmix.core.TimeSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * Escalation rules for service requests. Kept out of the view controller so the same
 * rules apply to any caller (UI, REST, scheduled job).
 */
@Service
public class ServiceRequestEscalationService {

    /** Statuses that close a request — a closed request is never overdue. */
    private static final Set<RequestStatus> CLOSED_STATUSES =
            EnumSet.of(RequestStatus.DONE, RequestStatus.CANCELLED);

    private final DataManager dataManager;
    private final TimeSource timeSource;

    public ServiceRequestEscalationService(DataManager dataManager, TimeSource timeSource) {
        this.dataManager = dataManager;
        this.timeSource = timeSource;
    }

    /**
     * A request can be escalated while it is overdue (due date in the past) and still open.
     */
    public boolean isEscalatable(ServiceRequest request) {
        return request.getDueDate() != null
                && request.getDueDate().isBefore(timeSource.now().toLocalDate())
                && !CLOSED_STATUSES.contains(request.getStatus());
    }

    /**
     * Raises the request to {@link RequestPriority#CRITICAL} and records the escalation
     * in its description.
     *
     * @return the saved request
     * @throws IllegalStateException if the request is not overdue and open
     */
    @Transactional
    public ServiceRequest escalate(UUID requestId) {
        ServiceRequest request = dataManager.load(ServiceRequest.class)
                .id(requestId)
                .one();

        if (!isEscalatable(request)) {
            throw new IllegalStateException(
                    "Service request %s is not overdue and open".formatted(request.getNumber()));
        }

        request.setPriority(RequestPriority.CRITICAL);
        request.setDescription(
                prependEscalationLine(request.getDescription(), timeSource.now().toLocalDate()));

        return dataManager.save(request);
    }

    private String prependEscalationLine(String description, LocalDate today) {
        String line = "[ESCALATED on " + today + "]";
        return description == null || description.isBlank()
                ? line
                : line + "\n" + description;
    }
}
