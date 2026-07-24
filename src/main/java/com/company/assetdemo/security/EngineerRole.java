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
 * Инженер: работает со своими заявками и нарядами, справочники — только чтение.
 * ВНИМАНИЕ: ui.loginToUi обязателен — без него роль не пустит в UI.
 */
@ResourceRole(name = "Engineer", code = EngineerRole.CODE)
public interface EngineerRole {
    String CODE = "engineer";

    @SpecificPolicy(resources = "ui.loginToUi")
    void loginToUi();

    @MenuPolicy(menuIds = {"Equipment.list", "ServiceRequest.list", "WorkOrder.list"})
    @ViewPolicy(viewIds = {"MainView", "Equipment.list", "Equipment.detail",
            "EquipmentComponent.detail",
            "ServiceRequest.list", "ServiceRequest.detail",
            "WorkOrder.list", "WorkOrder.detail"})
    void views();

    @EntityPolicy(entityClass = ServiceRequest.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = ServiceRequest.class, attributes = "*",
            action = EntityAttributePolicyAction.MODIFY)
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

    // User только на чтение: комбобокс исполнителя в WorkOrder.detail грузит User корневым запросом
    @EntityPolicy(entityClass = User.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = User.class, attributes = "*",
            action = EntityAttributePolicyAction.VIEW)
    void user();
}
