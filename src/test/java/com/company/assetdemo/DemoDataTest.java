package com.company.assetdemo;

import com.company.assetdemo.entity.*;
import com.company.assetdemo.init.DemoDataInitializer;
import io.jmix.core.DataManager;
import io.jmix.core.security.SystemAuthenticator;
import io.jmix.securitydata.entity.RoleAssignmentEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// по образцу AssetModelTest/UserTest: @SpringBootTest + @ActiveProfiles("test") —
// без него тест бьёт по основному dev-датастору вместо изолированного тестового.
// Тестовый datastore файловый (application-test.properties -> hsqldb:file:...assetdemo_test)
// и переживает между запусками gradle, поэтому в @AfterEach явно удаляем всё,
// что создаёт populateIfEmpty() — по именованным маркерам демо-данных,
// в порядке, безопасном по внешним ключам.
@SpringBootTest
@ActiveProfiles("test")
class DemoDataTest {

    private static final List<String> DEMO_SITE_NAMES = List.of(
            "Площадка «Северная»", "Площадка «Южная»", "Площадка «Волжская»");
    private static final List<String> DEMO_USERNAMES = List.of("ivanov", "petrov", "sidorova");
    private static final List<String> DEMO_EQUIPMENT_TYPE_CODES =
            List.of("LATHE", "MILL", "CRANE", "COMPRESSOR");

    @Autowired
    DemoDataInitializer initializer;

    @Autowired
    DataManager dataManager;

    @Autowired
    SystemAuthenticator authenticator;

    private long count(String jpql) {
        return dataManager.loadValue(jpql, Long.class).one();
    }

    @Test
    void populateIsIdempotentAndCoversDemoBlocks() {
        authenticator.runWithSystem(() -> {
            initializer.populateIfEmpty();
            long sites = count("select count(e) from Site e");
            long equipment = count("select count(e) from Equipment e");
            long requests = count("select count(e) from ServiceRequest e");
            long orders = count("select count(e) from WorkOrder e");

            assertEquals(3, sites);
            assertTrue(equipment >= 12, "минимум 12 единиц оборудования");
            assertTrue(requests >= 20, "минимум 20 заявок");
            assertTrue(orders >= 10, "минимум 10 нарядов");

            // просроченные заявки для live-блока фильтра
            long overdue = dataManager.loadValue(
                            "select count(e) from ServiceRequest e " +
                            "where e.dueDate < :today and e.status <> 'DONE' and e.status <> 'CANCELLED'",
                            Long.class)
                    .parameter("today", LocalDate.now())
                    .one();
            assertTrue(overdue >= 5, "минимум 5 просроченных заявок");

            // заявки минимум на двух площадках — для row-level демо
            long sitesWithRequests = count(
                    "select count(distinct e.equipment.site.id) from ServiceRequest e");
            assertTrue(sitesWithRequests >= 2);

            // повторный вызов не дублирует
            initializer.populateIfEmpty();
            assertEquals(sites, count("select count(e) from Site e"));
            assertEquals(requests, count("select count(e) from ServiceRequest e"));
        });
    }

    @AfterEach
    void tearDown() {
        authenticator.runWithSystem(() -> {
            // 1. Наряды — ссылаются на заявки и на пользователей (assignee)
            //    'WO-10%' — узкий диапазон демо-данных (WO-1001..WO-1010), не пересекается
            //    с фикстурами AssetModelTest в общей файловой тестовой БД
            dataManager.load(WorkOrder.class)
                    .query("e.number like 'WO-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 2. Заявки — ссылаются на оборудование
            //    'SR-10%' — узкий диапазон демо-данных (SR-1001..SR-1020), аналогично WO/EQ
            dataManager.load(ServiceRequest.class)
                    .query("e.number like 'SR-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 3. Назначения ролей — по имени пользователя, до удаления пользователей
            dataManager.load(RoleAssignmentEntity.class)
                    .query("e.username in :usernames")
                    .parameter("usernames", DEMO_USERNAMES)
                    .list()
                    .forEach(dataManager::remove);
            // 4. Пользователи — ссылаются на площадку
            dataManager.load(User.class)
                    .query("e.username in :usernames")
                    .parameter("usernames", DEMO_USERNAMES)
                    .list()
                    .forEach(dataManager::remove);
            // 5. Компоненты — ссылаются на оборудование
            dataManager.load(EquipmentComponent.class)
                    .query("e.equipment.serialNumber like 'EQ-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 6. Оборудование — ссылается на тип и площадку
            dataManager.load(Equipment.class)
                    .query("e.serialNumber like 'EQ-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 7. Типы оборудования
            dataManager.load(EquipmentType.class)
                    .query("e.code in :codes")
                    .parameter("codes", DEMO_EQUIPMENT_TYPE_CODES)
                    .list()
                    .forEach(dataManager::remove);
            // 8. Площадки — последними, на них ссылались оборудование и пользователи
            dataManager.load(Site.class)
                    .query("e.name in :names")
                    .parameter("names", DEMO_SITE_NAMES)
                    .list()
                    .forEach(dataManager::remove);
        });
    }
}
