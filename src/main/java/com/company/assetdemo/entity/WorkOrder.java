package com.company.assetdemo.entity;

import io.jmix.core.entity.annotation.JmixGeneratedValue;
import io.jmix.core.metamodel.annotation.DependsOnProperties;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import io.jmix.core.metamodel.annotation.JmixProperty;
import org.springframework.lang.Nullable;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

@JmixEntity
@Table(name = "WORK_ORDER", indexes = {
        @Index(name = "IDX_WORK_ORDER_SERVICE_REQUEST", columnList = "SERVICE_REQUEST_ID"),
        @Index(name = "IDX_WORK_ORDER_ASSIGNEE", columnList = "ASSIGNEE_ID")
})
@Entity
public class WorkOrder {
    @JmixGeneratedValue
    @Column(name = "ID", nullable = false)
    @Id
    private UUID id;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Integer version;

    @InstanceName
    @Column(name = "NUMBER_", nullable = false)
    private String number;

    @JoinColumn(name = "SERVICE_REQUEST_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ServiceRequest serviceRequest;

    @JoinColumn(name = "ASSIGNEE_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private User assignee;

    @Column(name = "STAGE")
    private String stage;

    @Column(name = "PLANNED_START")
    private LocalDate plannedStart;

    @Column(name = "PLANNED_END")
    private LocalDate plannedEnd;

    /**
     * Read-only computed name of the assignee, shown on the Kanban card.
     * Kanban user mappings must be String property paths, never the User entity itself.
     */
    @JmixProperty
    @DependsOnProperties("assignee")
    @Nullable
    public String getAssigneeName() {
        if (assignee == null) {
            return null;
        }
        String first = assignee.getFirstName() != null ? assignee.getFirstName() : "";
        String last = assignee.getLastName() != null ? assignee.getLastName() : "";
        String fullName = (first + " " + last).trim();
        return fullName.isEmpty() ? assignee.getUsername() : fullName;
    }

    public WorkOrderStage getStage() {
        return stage == null ? null : WorkOrderStage.fromId(stage);
    }

    public void setStage(WorkOrderStage stage) {
        this.stage = stage == null ? null : stage.getId();
    }

    // standard getters/setters for the remaining fields
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public ServiceRequest getServiceRequest() { return serviceRequest; }
    public void setServiceRequest(ServiceRequest serviceRequest) { this.serviceRequest = serviceRequest; }
    public User getAssignee() { return assignee; }
    public void setAssignee(User assignee) { this.assignee = assignee; }
    public LocalDate getPlannedStart() { return plannedStart; }
    public void setPlannedStart(LocalDate plannedStart) { this.plannedStart = plannedStart; }
    public LocalDate getPlannedEnd() { return plannedEnd; }
    public void setPlannedEnd(LocalDate plannedEnd) { this.plannedEnd = plannedEnd; }
}
