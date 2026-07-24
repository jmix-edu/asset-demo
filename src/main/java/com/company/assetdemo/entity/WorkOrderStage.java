package com.company.assetdemo.entity;

import io.jmix.core.metamodel.datatype.EnumClass;
import org.springframework.lang.Nullable;

public enum WorkOrderStage implements EnumClass<String> {

    BACKLOG("BACKLOG"),
    ASSIGNED("ASSIGNED"),
    IN_PROGRESS("IN_PROGRESS"),
    REVIEW("REVIEW"),
    DONE("DONE");

    private final String id;

    WorkOrderStage(String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Nullable
    public static WorkOrderStage fromId(String id) {
        for (WorkOrderStage at : WorkOrderStage.values()) {
            if (at.getId().equals(id)) {
                return at;
            }
        }
        return null;
    }
}
