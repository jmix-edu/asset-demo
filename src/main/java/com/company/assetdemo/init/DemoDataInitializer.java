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
 * Демо-данные стенда. Идемпотентно: если площадки уже есть — ничего не делает.
 * RU-строки собраны в константах — при EN-прогоне эфира заменить только их.
 */
@Component
public class DemoDataInitializer {

    private static final String[][] SITES = {
            {"Площадка «Северная»", "Самара", "ул. Заводская, 1"},
            {"Площадка «Южная»", "Самара", "ш. Промышленное, 15"},
            {"Площадка «Волжская»", "Саратов", "пр. Машиностроителей, 7"},
    };
    private static final String[][] TYPES = {
            {"Токарный станок", "LATHE"},
            {"Фрезерный станок", "MILL"},
            {"Кран мостовой", "CRANE"},
            {"Компрессор", "COMPRESSOR"},
    };
    private static final String[] COMPONENT_NAMES =
            {"Шпиндель", "Редуктор", "Электродвигатель", "Панель управления"};
    private static final String[] REQUEST_DESCRIPTIONS = {
            "## Течь масла\nОбнаружена течь в узле подачи. **Требуется** замена уплотнителя.",
            "## Вибрация\nПовышенная вибрация на холостом ходу:\n\n- проверить крепёж\n- проверить подшипники",
            "## Плановый осмотр\nЕжеквартальный осмотр по регламенту `ТО-3`.",
            "## Не запускается\nПри включении срабатывает защита. Журнал ошибок приложу отдельно.",
    };
    // {username, firstName, lastName} — все RU-имена собраны здесь для лёгкой замены на EN
    private static final String[][] USERS = {
            {"ivanov", "Иван", "Иванов"},
            {"petrov", "Пётр", "Петров"},
            {"sidorova", "Анна", "Сидорова"},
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
        // в профиле "test" данные наполняет сам тест явным вызовом populateIfEmpty()
        // на изолированной тестовой БД — автозапуск по ApplicationStartedEvent здесь
        // не нужен и наполнял бы тестовый datastore до того, как тест готов к этому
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

        // 12 единиц оборудования, равномерно по площадкам и типам, по 2 компонента
        List<Equipment> equipmentList = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            Equipment eq = dataManager.create(Equipment.class);
            eq.setSerialNumber("EQ-%04d".formatted(1001 + i));
            eq.setName(TYPES[i % TYPES.length][0] + " №" + (i + 1));
            eq.setType(types.get(i % types.size()));
            eq.setSite(sites.get(i % sites.size()));
            // последняя единица (EQ-1012) — единственная списанная, чтобы статус
            // DECOMMISSIONED тоже был представлен в демо-данных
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

        // sites.get(0)/(1) — привязка инженеров к площадкам «Северная»/«Южная»; менеджер — без площадки (видит все)
        User ivanov = createUser(saveContext, USERS[0], sites.get(0));
        User petrov = createUser(saveContext, USERS[1], sites.get(1));
        User sidorova = createUser(saveContext, USERS[2], null);
        assignRole(saveContext, ivanov, EngineerRole.CODE);
        assignRole(saveContext, petrov, EngineerRole.CODE);
        assignRole(saveContext, sidorova, ManagerRole.CODE);
        // доступ к чату AI Tools
        assignRole(saveContext, sidorova, AiToolsChatUserRole.CODE);

        // 20 заявок (SR-1001..SR-1020, диапазон 1001+ — чтобы не пересекаться с фикстурами
        // AssetModelTest в общей файловой тестовой БД): первые 6 — гарантированно просроченные
        // и незакрытые, оставшиеся 14 — по кругу всех 4 статусов, включая CANCELLED.
        List<ServiceRequest> requests = new ArrayList<>();
        // первые 6: принудительно NEW/IN_PROGRESS (не DONE/CANCELLED) — иначе просроченных
        // незакрытых заявок может оказаться меньше 6, если общий цикл статусов «наедет»
        // на закрывающий статус именно в этом диапазоне
        RequestStatus[] overdueStatuses = {RequestStatus.NEW, RequestStatus.IN_PROGRESS};
        // оставшиеся 14: полный цикл по всем статусам, чтобы в демо-данных встречались все 4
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
            // первые 6 незакрытых — просроченные (для live-блока фильтра)
            sr.setDueDate(i < 6 ? LocalDate.now().minusDays(3 + i)
                                : LocalDate.now().plusDays(2 + i));
            if (sr.getStatus() == RequestStatus.DONE || sr.getStatus() == RequestStatus.CANCELLED) {
                sr.setClosedDate(LocalDate.now().minusDays(1));
            }
            requests.add(sr);
            saveContext.saving(sr);
        }

        // 10 нарядов по стадиям канбана (WO-1001..WO-1010 — тот же disjoint-диапазон, что у SR/EQ)
        WorkOrderStage[] stages = WorkOrderStage.values();
        for (int i = 0; i < 10; i++) {
            WorkOrder wo = dataManager.create(WorkOrder.class);
            wo.setNumber("WO-%04d".formatted(1001 + i));
            wo.setServiceRequest(requests.get(i));
            wo.setAssignee(i % 2 == 0 ? ivanov : petrov);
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
