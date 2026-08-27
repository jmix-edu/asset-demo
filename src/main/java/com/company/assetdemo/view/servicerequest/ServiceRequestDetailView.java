package com.company.assetdemo.view.servicerequest;

import com.company.assetdemo.entity.ServiceRequest;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.component.jpqlfilter.JpqlFilter;
import io.jmix.flowui.view.*;

import java.time.LocalDate;

@Route(value = "service-requests/:id", layout = MainView.class)
@ViewController(id = "ServiceRequest.detail")
@ViewDescriptor(path = "service-request-detail-view.xml")
@EditedEntityContainer("serviceRequestDc")
public class ServiceRequestDetailView extends StandardDetailView<ServiceRequest> {
    
}
