package com.company.assetdemo.view.servicerequest;

import com.company.assetdemo.entity.ServiceRequest;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "service-requests", layout = MainView.class)
@ViewController(id = "ServiceRequest.list")
@ViewDescriptor(path = "service-request-list-view.xml")
@LookupComponent("serviceRequestsDataGrid")
@DialogMode(width = "64em")
public class ServiceRequestListView extends StandardListView<ServiceRequest> {
}
