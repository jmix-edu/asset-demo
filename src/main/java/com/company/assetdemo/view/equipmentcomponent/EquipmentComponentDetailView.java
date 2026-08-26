package com.company.assetdemo.view.equipmentcomponent;

import com.company.assetdemo.entity.EquipmentComponent;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

// Dialog detail view for the Equipment.components composition — not in the menu, opened
// from the nested DataGrid on equipment-detail-view.xml (createAction/editAction).
@Route(value = "equipment-components/:id", layout = MainView.class)
@ViewController(id = "EquipmentComponent.detail")
@ViewDescriptor(path = "equipment-component-detail-view.xml")
@EditedEntityContainer("equipmentComponentDc")
@DialogMode(width = "40em")
public class EquipmentComponentDetailView extends StandardDetailView<EquipmentComponent> {
}
