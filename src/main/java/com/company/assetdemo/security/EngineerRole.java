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
 * Engineer: works with their own service requests and work orders; reference data is
 * read-only. NOTE: ui.loginToUi is mandatory — without it the role can't log into the UI.
 */
@ResourceRole(name = "Engineer", code = EngineerRole.CODE)
public interface EngineerRole {
    String CODE = "engineer";

    @SpecificPolicy(resources = "ui.loginToUi")
    void loginToUi();

    @MenuPolicy(menuIds = {
            "Equipment.list",
            "ServiceRequest.list",
            "WorkOrder.list",
            "WorkOrder.kanban"
    })
    @ViewPolicy(viewIds = {
            "MainView",
            "Equipment.list",
            "Equipment.detail",
            "EquipmentComponent.detail",
            "ServiceRequest.list",
            "ServiceRequest.detail",
            "WorkOrder.list",
            "WorkOrder.detail",
            "WorkOrder.kanban"
    })
    void views();

    @EntityAttributePolicy(entityClass = ServiceRequest.class,
            attributes = "priority", action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityClass = ServiceRequest.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = ServiceRequest.class,
            attributes = {
                    "id",
                    "version",
                    "number",
                    "equipment",
                    "status",
                    "description",
                    "dueDate",
                    "closedDate",
                    "createdBy",
                    "createdDate"
            }, action = EntityAttributePolicyAction.MODIFY)
    void serviceRequest();

    @EntityPolicy(entityClass = WorkOrder.class,
            actions = {EntityPolicyAction.READ, EntityPolicyAction.UPDATE})
    @EntityAttributePolicy(entityClass = WorkOrder.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
    void workOrder();

    @EntityPolicy(entityClass = Equipment.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = Equipment.class, attributes = "*",
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityClass = EquipmentComponent.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = EquipmentComponent.class, attributes = "*",
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityClass = EquipmentType.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = EquipmentType.class, attributes = "*",
            action = EntityAttributePolicyAction.VIEW)
    @EntityPolicy(entityClass = Site.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = Site.class, attributes = "*",
            action = EntityAttributePolicyAction.VIEW)
    void readReference();

    // User is read-only: the assignee combo box in WorkOrder.detail loads User via a root query
    @EntityPolicy(entityClass = User.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = User.class, attributes = "*",
            action = EntityAttributePolicyAction.VIEW)
    void user();
}
