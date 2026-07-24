package com.company.assetdemo.view.workorder;

import com.company.assetdemo.entity.WorkOrder;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "work-orders/:id", layout = MainView.class)
@ViewController(id = "WorkOrder.detail")
@ViewDescriptor(path = "work-order-detail-view.xml")
@EditedEntityContainer("workOrderDc")
public class WorkOrderDetailView extends StandardDetailView<WorkOrder> {
}
