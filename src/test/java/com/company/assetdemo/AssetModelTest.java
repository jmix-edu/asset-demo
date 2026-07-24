package com.company.assetdemo;

import com.company.assetdemo.entity.*;
import io.jmix.core.DataManager;
import io.jmix.core.security.SystemAuthenticator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

// по образцу UserTest из болванки: та же аннотация класса — @SpringBootTest +
// @ActiveProfiles("test") (иначе тест бьёт по основному dev-датастору вместо
// изолированного тестового) — и способ очистки (явное удаление созданных сущностей
// в @AfterEach, тестовый datastore файловый и переживает между запусками gradle).
@SpringBootTest
@ActiveProfiles("test")
class AssetModelTest {

    @Autowired
    DataManager dataManager;

    @Autowired
    SystemAuthenticator authenticator;

    Site savedSite;
    EquipmentType savedType;
    Equipment savedEquipment;
    EquipmentComponent savedComponent;

    // сущности второго теста (createServiceRequestWithWorkOrder) — отдельные поля,
    // чтобы не перезатирать savedSite/savedType/savedEquipment первого теста
    Site savedSite2;
    EquipmentType savedType2;
    Equipment savedEquipment2;
    ServiceRequest savedServiceRequest;
    WorkOrder savedWorkOrder;

    @Test
    void createAndLoadEquipmentGraph() {
        authenticator.runWithSystem(() -> {
            Site site = dataManager.create(Site.class);
            site.setName("Тестовая площадка");
            site.setRegion("Тест");

            EquipmentType type = dataManager.create(EquipmentType.class);
            type.setName("Станок");
            type.setCode("MACHINE");

            Equipment eq = dataManager.create(Equipment.class);
            eq.setSerialNumber("EQ-0001");
            eq.setName("Станок №1");
            eq.setType(type);
            eq.setSite(site);
            eq.setStatus(EquipmentStatus.IN_SERVICE);
            eq.setCommissionedDate(LocalDate.now().minusYears(1));

            EquipmentComponent comp = dataManager.create(EquipmentComponent.class);
            comp.setName("Шпиндель");
            comp.setPartNumber("SP-100");
            comp.setEquipment(eq);

            dataManager.save(site, type, eq, comp);
            savedSite = site;
            savedType = type;
            savedEquipment = eq;
            savedComponent = comp;

            Equipment loaded = dataManager.load(Equipment.class)
                    .query("select e from Equipment e where e.serialNumber = :sn")
                    .parameter("sn", "EQ-0001")
                    .fetchPlan(fp -> fp.addFetchPlan("_base")
                            .add("site", "_base").add("type", "_base").add("components", "_base"))
                    .one();
            assertEquals("Станок №1", loaded.getName());
            assertEquals(EquipmentStatus.IN_SERVICE, loaded.getStatus());
            assertEquals(1, loaded.getComponents().size());
        });
    }

    @Test
    void createServiceRequestWithWorkOrder() {
        authenticator.runWithSystem(() -> {
            Site site = dataManager.create(Site.class);
            site.setName("Площадка СР");
            EquipmentType type = dataManager.create(EquipmentType.class);
            type.setName("Компрессор");
            Equipment eq = dataManager.create(Equipment.class);
            eq.setSerialNumber("EQ-0002");
            eq.setName("Компрессор №2");
            eq.setType(type);
            eq.setSite(site);

            ServiceRequest sr = dataManager.create(ServiceRequest.class);
            sr.setNumber("SR-0001");
            sr.setEquipment(eq);
            sr.setPriority(RequestPriority.HIGH);
            sr.setStatus(RequestStatus.NEW);
            sr.setDescription("## Течь масла\nОбнаружена течь в узле подачи.");
            sr.setDueDate(LocalDate.now().plusDays(3));

            WorkOrder wo = dataManager.create(WorkOrder.class);
            wo.setNumber("WO-0001");
            wo.setServiceRequest(sr);
            wo.setStage(WorkOrderStage.BACKLOG);

            dataManager.save(site, type, eq, sr, wo);
            savedSite2 = site;
            savedType2 = type;
            savedEquipment2 = eq;
            savedServiceRequest = sr;
            savedWorkOrder = wo;

            WorkOrder loaded = dataManager.load(WorkOrder.class)
                    .query("select w from WorkOrder w where w.number = :n")
                    .parameter("n", "WO-0001")
                    .fetchPlan(fp -> fp.addFetchPlan("_base").add("serviceRequest", "_base"))
                    .one();
            assertEquals(WorkOrderStage.BACKLOG, loaded.getStage());
            assertEquals("SR-0001", loaded.getServiceRequest().getNumber());
            assertNotNull(loaded.getServiceRequest().getCreatedDate());
        });
    }

    @AfterEach
    void tearDown() {
        authenticator.runWithSystem(() -> {
            if (savedComponent != null) dataManager.remove(savedComponent);
            if (savedEquipment != null) dataManager.remove(savedEquipment);
            if (savedType != null) dataManager.remove(savedType);
            if (savedSite != null) dataManager.remove(savedSite);

            if (savedWorkOrder != null) dataManager.remove(savedWorkOrder);
            if (savedServiceRequest != null) dataManager.remove(savedServiceRequest);
            if (savedEquipment2 != null) dataManager.remove(savedEquipment2);
            if (savedType2 != null) dataManager.remove(savedType2);
            if (savedSite2 != null) dataManager.remove(savedSite2);
        });
    }
}
