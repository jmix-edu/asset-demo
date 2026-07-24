package com.company.assetdemo.view.equipmenttype;

import com.company.assetdemo.entity.EquipmentType;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "equipment-types", layout = MainView.class)
@ViewController(id = "EquipmentType.list")
@ViewDescriptor(path = "equipment-type-list-view.xml")
@LookupComponent("equipmentTypesDataGrid")
@DialogMode(width = "64em")
public class EquipmentTypeListView extends StandardListView<EquipmentType> {
}
