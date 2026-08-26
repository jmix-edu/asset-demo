package com.company.assetdemo.init;

import com.company.assetdemo.entity.*;
import com.company.assetdemo.security.EngineerRole;
import com.company.assetdemo.security.ManagerRole;
import io.jmix.aitoolsflowui.security.role.AiToolsChatUserRole;
import io.jmix.core.DataManager;
import io.jmix.core.SaveContext;
import io.jmix.core.security.SystemAuthenticator;
import io.jmix.securitydata.entity.RoleAssignmentEntity;
import io.jmix.security.role.assignment.RoleAssignmentRoleType;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Demo data for the stand. Idempotent: does nothing if sites already exist.
 * String data (EN — the broadcast is for an international audience) is collected in constants.
 */
@Component
public class DemoDataInitializer {

    private static final String[][] SITES = {
            {"North Site", "Michigan", "1 Market St."},
            {"South Site", "Michigan", "15 Station Ave."},
            {"Riverside Site", "Ohio", "7 Riverwalk Blvd."},
    };
    private static final String[][] TYPES = {
            {"Espresso machine", "ESPRESSO"},
            {"Coffee grinder", "GRINDER"},
            {"Refrigerator", "FRIDGE"},
            {"Compressor", "COMPRESSOR"},
    };
    private static final String[] COMPONENT_NAMES =
            {"Brew group", "Burr set", "Water pump", "Control panel"};
    private static final String[] REQUEST_DESCRIPTIONS = {
            "## Water leak\nLeak detected under the brew group. Seal replacement **required**.",
            "## Grinder vibration\nExcessive vibration under load:\n\n- check burr wear\n- check mounting bolts",
            "## Scheduled inspection\nQuarterly inspection per the `PM-3` maintenance procedure.",
            "## Does not start\nProtection trips on power-up. Error log to be attached separately.",
    };
    // {username, firstName, lastName} — demo data in EN (the broadcast is for an international audience)
    private static final String[][] USERS = {
            {"miller", "John", "Miller"},
            {"brown", "Peter", "Brown"},
            {"davis", "Anna", "Davis"},
    };

    private final DataManager dataManager;
    private final SystemAuthenticator authenticator;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public DemoDataInitializer(DataManager dataManager,
                               SystemAuthenticator authenticator,
                               PasswordEncoder passwordEncoder,
                               Environment environment) {
        this.dataManager = dataManager;
        this.authenticator = authenticator;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @EventListener(ApplicationStartedEvent.class)
    public void onApplicationStarted() {
        // in the "test" profile, the test itself populates data via an explicit populateIfEmpty()
        // call against an isolated test DB — auto-run on ApplicationStartedEvent is not needed here
        // and would populate the test datastore before the test is ready for it
        if (environment.acceptsProfiles(Profiles.of("test"))) {
            return;
        }
        authenticator.runWithSystem(this::populateIfEmpty);
    }

    public void populateIfEmpty() {
        Long siteCount = dataManager.loadValue("select count(e) from Site e", Long.class).one();
        if (siteCount > 0) {
            return;
        }
        SaveContext saveContext = new SaveContext();

        List<Site> sites = new ArrayList<>();
        for (String[] s : SITES) {
            Site site = dataManager.create(Site.class);
            site.setName(s[0]);
            site.setRegion(s[1]);
            site.setAddress(s[2]);
            sites.add(site);
            saveContext.saving(site);
        }

        List<EquipmentType> types = new ArrayList<>();
        for (String[] t : TYPES) {
            EquipmentType type = dataManager.create(EquipmentType.class);
            type.setName(t[0]);
            type.setCode(t[1]);
            types.add(type);
            saveContext.saving(type);
        }

        // 12 pieces of equipment, evenly spread across sites and types, 2 components each
        List<Equipment> equipmentList = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            Equipment eq = dataManager.create(Equipment.class);
            eq.setSerialNumber("EQ-%04d".formatted(1001 + i));
            eq.setName(TYPES[i % TYPES.length][0] + " #" + (i + 1));
            eq.setType(types.get(i % types.size()));
            eq.setSite(sites.get(i % sites.size()));
            // the last unit (EQ-1012) is the only decommissioned one, so the
            // DECOMMISSIONED status is also represented in the demo data
            eq.setStatus(i == 11 ? EquipmentStatus.DECOMMISSIONED
                                : i % 5 == 0 ? EquipmentStatus.UNDER_MAINTENANCE
                                : EquipmentStatus.IN_SERVICE);
            eq.setCommissionedDate(LocalDate.now().minusMonths(6L + i * 3));
            equipmentList.add(eq);
            saveContext.saving(eq);
            for (int c = 0; c < 2; c++) {
                EquipmentComponent comp = dataManager.create(EquipmentComponent.class);
                comp.setName(COMPONENT_NAMES[(i + c) % COMPONENT_NAMES.length]);
                comp.setPartNumber("P-%04d".formatted(i * 10 + c));
                comp.setInstalledDate(eq.getCommissionedDate());
                comp.setEquipment(eq);
                saveContext.saving(comp);
            }
        }

        // sites.get(0)/(1) — engineers tied to the North/South sites; the manager has no site (sees all)
        User miller = createUser(saveContext, USERS[0], sites.get(0));
        User brown = createUser(saveContext, USERS[1], sites.get(1));
        User davis = createUser(saveContext, USERS[2], null);
        assignRole(saveContext, miller, EngineerRole.CODE);
        assignRole(saveContext, brown, EngineerRole.CODE);
        assignRole(saveContext, davis, ManagerRole.CODE);
        // access to the AI Tools chat
        assignRole(saveContext, davis, AiToolsChatUserRole.CODE);

        // 20 service requests (SR-1001..SR-1020, the 1001+ range keeps them disjoint from
        // AssetModelTest fixtures in the shared file-based test DB): the first 6 are guaranteed
        // overdue and not closed, the remaining 14 cycle through all 4 statuses, including CANCELLED.
        List<ServiceRequest> requests = new ArrayList<>();
        // first 6: forced to NEW/IN_PROGRESS (not DONE/CANCELLED) — otherwise the count of
        // overdue, not-closed requests could drop below 6 if the general status cycle happens
        // to land on a closing status within exactly this range
        RequestStatus[] overdueStatuses = {RequestStatus.NEW, RequestStatus.IN_PROGRESS};
        // remaining 14: a full cycle through all statuses so all 4 appear in the demo data
        RequestStatus[] statusCycle = {RequestStatus.NEW, RequestStatus.IN_PROGRESS,
                RequestStatus.DONE, RequestStatus.CANCELLED};
        RequestPriority[] priorities = RequestPriority.values();
        for (int i = 0; i < 20; i++) {
            ServiceRequest sr = dataManager.create(ServiceRequest.class);
            sr.setNumber("SR-%04d".formatted(1001 + i));
            sr.setEquipment(equipmentList.get(i % equipmentList.size()));
            sr.setPriority(priorities[i % priorities.length]);
            sr.setStatus(i < 6 ? overdueStatuses[i % overdueStatuses.length]
                                : statusCycle[i % statusCycle.length]);
            sr.setDescription(REQUEST_DESCRIPTIONS[i % REQUEST_DESCRIPTIONS.length]);
            // the first 6 not-closed requests are overdue (for the live filter block)
            sr.setDueDate(i < 6 ? LocalDate.now().minusDays(3 + i)
                                : LocalDate.now().plusDays(2 + i));
            if (sr.getStatus() == RequestStatus.DONE || sr.getStatus() == RequestStatus.CANCELLED) {
                sr.setClosedDate(LocalDate.now().minusDays(1));
            }
            requests.add(sr);
            saveContext.saving(sr);
        }

        // 10 work orders across kanban stages (WO-1001..WO-1010 — the same disjoint range as SR/EQ)
        WorkOrderStage[] stages = WorkOrderStage.values();
        for (int i = 0; i < 10; i++) {
            WorkOrder wo = dataManager.create(WorkOrder.class);
            wo.setNumber("WO-%04d".formatted(1001 + i));
            wo.setServiceRequest(requests.get(i));
            wo.setAssignee(i % 2 == 0 ? miller : brown);
            wo.setStage(stages[i % stages.length]);
            wo.setPlannedStart(LocalDate.now().plusDays(i));
            wo.setPlannedEnd(LocalDate.now().plusDays(i + 3));
            saveContext.saving(wo);
        }

        dataManager.save(saveContext);
    }

    private User createUser(SaveContext saveContext, String[] userData, Site site) {
        User user = dataManager.create(User.class);
        user.setUsername(userData[0]);
        user.setFirstName(userData[1]);
        user.setLastName(userData[2]);
        user.setPassword(passwordEncoder.encode("1"));
        user.setActive(true);
        user.setSite(site);
        saveContext.saving(user);
        return user;
    }

    private void assignRole(SaveContext saveContext, User user, String roleCode) {
        RoleAssignmentEntity assignment = dataManager.create(RoleAssignmentEntity.class);
        assignment.setUsername(user.getUsername());
        assignment.setRoleCode(roleCode);
        assignment.setRoleType(RoleAssignmentRoleType.RESOURCE);
        saveContext.saving(assignment);
    }
}
