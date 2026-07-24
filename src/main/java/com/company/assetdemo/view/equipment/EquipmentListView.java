package com.company.assetdemo.view.equipment;

import com.company.assetdemo.entity.Equipment;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "equipment", layout = MainView.class)
@ViewController(id = "Equipment.list")
@ViewDescriptor(path = "equipment-list-view.xml")
@LookupComponent("equipmentsDataGrid")
@DialogMode(width = "64em")
public class EquipmentListView extends StandardListView<Equipment> {
}
