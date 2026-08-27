package com.company.assetdemo.view.servicerequest;

import com.company.assetdemo.entity.ServiceRequest;
import com.company.assetdemo.service.ServiceRequestEscalationService;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.component.grid.DataGrid;
import io.jmix.flowui.kit.action.ActionPerformedEvent;
import io.jmix.flowui.model.CollectionLoader;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "service-requests", layout = MainView.class)
@ViewController(id = "ServiceRequest.list")
@ViewDescriptor(path = "service-request-list-view.xml")
@LookupComponent("serviceRequestsDataGrid")
@DialogMode(width = "64em")
public class ServiceRequestListView extends StandardListView<ServiceRequest> {

    @ViewComponent
    private DataGrid<ServiceRequest> serviceRequestsDataGrid;
    @ViewComponent
    private CollectionLoader<ServiceRequest> serviceRequestsDl;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private ServiceRequestEscalationService escalationService;
    @Autowired
    private Notifications notifications;

    @Subscribe("serviceRequestsDataGrid.escalateAction")
    public void onServiceRequestsDataGridEscalate(final ActionPerformedEvent event) {
        ServiceRequest selected = serviceRequestsDataGrid.getSingleSelectedItem();
        if (selected == null) {
            return;
        }

        if (!escalationService.isEscalatable(selected)) {
            notifications.create(messageBundle.getMessage("escalateNotApplicableNotification"))
                    .withType(Notifications.Type.WARNING)
                    .show();
            return;
        }

        ServiceRequest escalated = escalationService.escalate(selected.getId());
        serviceRequestsDl.load();

        notifications.create(messageBundle.formatMessage("escalatedNotification", escalated.getNumber()))
                .withType(Notifications.Type.SUCCESS)
                .show();
    }
}
