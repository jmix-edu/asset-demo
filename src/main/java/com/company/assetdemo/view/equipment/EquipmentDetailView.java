package com.company.assetdemo.view.equipment;

import com.company.assetdemo.entity.Equipment;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "equipment/:id", layout = MainView.class)
@ViewController(id = "Equipment.detail")
@ViewDescriptor(path = "equipment-detail-view.xml")
@EditedEntityContainer("equipmentDc")
public class EquipmentDetailView extends StandardDetailView<Equipment> {
}
