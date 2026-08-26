package com.company.assetdemo.entity;

import io.jmix.core.entity.annotation.JmixGeneratedValue;
import io.jmix.core.metamodel.annotation.Composition;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@JmixEntity
@Table(name = "EQUIPMENT", indexes = {
        @Index(name = "IDX_EQUIPMENT_TYPE", columnList = "TYPE_ID"),
        @Index(name = "IDX_EQUIPMENT_SITE", columnList = "SITE_ID")
})
@Entity
public class Equipment {
    @JmixGeneratedValue
    @Column(name = "ID", nullable = false)
    @Id
    private UUID id;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Integer version;

    @Column(name = "SERIAL_NUMBER", nullable = false, unique = true)
    private String serialNumber;

    @InstanceName
    @Column(name = "NAME", nullable = false)
    private String name;

    @JoinColumn(name = "TYPE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private EquipmentType type;

    @JoinColumn(name = "SITE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Site site;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "COMMISSIONED_DATE")
    private LocalDate commissionedDate;

    @Composition
    @OneToMany(mappedBy = "equipment")
    private List<EquipmentComponent> components;

    public EquipmentStatus getStatus() {
        return status == null ? null : EquipmentStatus.fromId(status);
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status == null ? null : status.getId();
    }

    // standard getters/setters for the remaining fields
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public EquipmentType getType() { return type; }
    public void setType(EquipmentType type) { this.type = type; }
    public Site getSite() { return site; }
    public void setSite(Site site) { this.site = site; }
    public LocalDate getCommissionedDate() { return commissionedDate; }
    public void setCommissionedDate(LocalDate commissionedDate) { this.commissionedDate = commissionedDate; }
    public List<EquipmentComponent> getComponents() { return components; }
    public void setComponents(List<EquipmentComponent> components) { this.components = components; }
}
