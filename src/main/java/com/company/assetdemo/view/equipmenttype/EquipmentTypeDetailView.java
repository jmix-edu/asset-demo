package com.company.assetdemo.view.equipmenttype;

import com.company.assetdemo.entity.EquipmentType;
import com.company.assetdemo.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.*;

@Route(value = "equipment-types/:id", layout = MainView.class)
@ViewController(id = "EquipmentType.detail")
@ViewDescriptor(path = "equipment-type-detail-view.xml")
@EditedEntityContainer("equipmentTypeDc")
public class EquipmentTypeDetailView extends StandardDetailView<EquipmentType> {
}
