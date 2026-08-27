package com.company.assetdemo.view.workorder;

import com.company.assetdemo.entity.WorkOrder;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "work-order-kanban", layout = MainView.class)
@ViewController(id = "WorkOrder.kanban")
@ViewDescriptor(path = "work-order-kanban-view.xml")
public class WorkOrderKanbanView extends StandardListView<WorkOrder> {
}
