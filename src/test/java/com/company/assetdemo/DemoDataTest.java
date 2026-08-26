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

// Modeled after AssetModelTest/UserTest: @SpringBootTest + @ActiveProfiles("test") —
// without it the test would hit the main dev datastore instead of the isolated test one.
// The test datastore is file-based (application-test.properties -> hsqldb:file:...assetdemo_test)
// and persists across gradle runs, so in @AfterEach we explicitly remove everything
// populateIfEmpty() creates — by named demo-data markers, in an order safe for foreign keys.
@SpringBootTest
@ActiveProfiles("test")
class DemoDataTest {

    private static final List<String> DEMO_SITE_NAMES = List.of(
            "North Site", "South Site", "Riverside Site");
    private static final List<String> DEMO_USERNAMES = List.of("miller", "brown", "davis");
    private static final List<String> DEMO_EQUIPMENT_TYPE_CODES =
            List.of("ESPRESSO", "GRINDER", "FRIDGE", "COMPRESSOR");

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
            assertTrue(equipment >= 12, "at least 12 pieces of equipment");
            assertTrue(requests >= 20, "at least 20 service requests");
            assertTrue(orders >= 10, "at least 10 work orders");

            // overdue requests for the live filter block
            long overdue = dataManager.loadValue(
                            "select count(e) from ServiceRequest e " +
                            "where e.dueDate < :today and e.status <> 'DONE' and e.status <> 'CANCELLED'",
                            Long.class)
                    .parameter("today", LocalDate.now())
                    .one();
            assertTrue(overdue >= 5, "at least 5 overdue service requests");

            // requests on at least two sites — for the row-level demo
            long sitesWithRequests = count(
                    "select count(distinct e.equipment.site.id) from ServiceRequest e");
            assertTrue(sitesWithRequests >= 2);

            // a repeated call does not duplicate data
            initializer.populateIfEmpty();
            assertEquals(sites, count("select count(e) from Site e"));
            assertEquals(requests, count("select count(e) from ServiceRequest e"));
        });
    }

    @AfterEach
    void tearDown() {
        authenticator.runWithSystem(() -> {
            // 1. Work orders — reference service requests and users (assignee)
            //    'WO-10%' — the narrow demo-data range (WO-1001..WO-1010), disjoint from
            //    AssetModelTest fixtures in the shared file-based test DB
            dataManager.load(WorkOrder.class)
                    .query("e.number like 'WO-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 2. Service requests — reference equipment
            //    'SR-10%' — the narrow demo-data range (SR-1001..SR-1020), same idea as WO/EQ
            dataManager.load(ServiceRequest.class)
                    .query("e.number like 'SR-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 3. Role assignments — by username, before removing users
            dataManager.load(RoleAssignmentEntity.class)
                    .query("e.username in :usernames")
                    .parameter("usernames", DEMO_USERNAMES)
                    .list()
                    .forEach(dataManager::remove);
            // 4. Users — reference a site
            dataManager.load(User.class)
                    .query("e.username in :usernames")
                    .parameter("usernames", DEMO_USERNAMES)
                    .list()
                    .forEach(dataManager::remove);
            // 5. Components — reference equipment
            dataManager.load(EquipmentComponent.class)
                    .query("e.equipment.serialNumber like 'EQ-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 6. Equipment — references a type and a site
            dataManager.load(Equipment.class)
                    .query("e.serialNumber like 'EQ-10%'")
                    .list()
                    .forEach(dataManager::remove);
            // 7. Equipment types
            dataManager.load(EquipmentType.class)
                    .query("e.code in :codes")
                    .parameter("codes", DEMO_EQUIPMENT_TYPE_CODES)
                    .list()
                    .forEach(dataManager::remove);
            // 8. Sites — last, since equipment and users referenced them
            dataManager.load(Site.class)
                    .query("e.name in :names")
                    .parameter("names", DEMO_SITE_NAMES)
                    .list()
                    .forEach(dataManager::remove);
        });
    }
}
