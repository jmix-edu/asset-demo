package com.company.assetdemo.view.workorder;

import com.company.assetdemo.entity.WorkOrder;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "work-orders", layout = MainView.class)
@ViewController(id = "WorkOrder.list")
@ViewDescriptor(path = "work-order-list-view.xml")
@LookupComponent("workOrdersDataGrid")
@DialogMode(width = "64em")
public class WorkOrderListView extends StandardListView<WorkOrder> {
}
