package com.company.assetdemo.security;

import com.company.assetdemo.entity.*;
import io.jmix.security.model.EntityAttributePolicyAction;
import io.jmix.security.model.EntityPolicyAction;
import io.jmix.security.role.annotation.EntityAttributePolicy;
import io.jmix.security.role.annotation.EntityPolicy;
import io.jmix.security.role.annotation.ResourceRole;
import io.jmix.security.role.annotation.SpecificPolicy;
import io.jmix.securityflowui.role.annotation.MenuPolicy;
import io.jmix.securityflowui.role.annotation.ViewPolicy;

/**
 * Manager: full access to all domain entities (equipment, service requests, work orders,
 * reference data). NOTE: ui.loginToUi is mandatory — without it the role can't log into the UI.
 */
@ResourceRole(name = "Manager", code = ManagerRole.CODE)
public interface ManagerRole {
    String CODE = "manager";

    @SpecificPolicy(resources = "ui.loginToUi")
    void loginToUi();

    @MenuPolicy(menuIds = {"Equipment.list", "ServiceRequest.list", "WorkOrder.list",
            "WorkOrder.kanban",
            "Site.list", "EquipmentType.list"})
    @ViewPolicy(viewIds = {"MainView", "Equipment.list", "Equipment.detail",
            "EquipmentComponent.detail",
            "ServiceRequest.list", "ServiceRequest.detail",
            "WorkOrder.list", "WorkOrder.detail", "WorkOrder.kanban",
            "Site.list", "Site.detail",
            "EquipmentType.list", "EquipmentType.detail"})
    void views();

    @EntityPolicy(entityClass = ServiceRequest.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = ServiceRequest.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
    @EntityPolicy(entityClass = WorkOrder.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = WorkOrder.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
    @EntityPolicy(entityClass = Equipment.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = Equipment.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
    @EntityPolicy(entityClass = EquipmentComponent.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = EquipmentComponent.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
    @EntityPolicy(entityClass = EquipmentType.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = EquipmentType.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
    @EntityPolicy(entityClass = Site.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = Site.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
    void domainEntities();

    // User is read-only: the assignee combo box in WorkOrder.detail loads User via a root query
    @EntityPolicy(entityClass = User.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = User.class, attributes = "*",
            action = EntityAttributePolicyAction.VIEW)
    void user();
}
