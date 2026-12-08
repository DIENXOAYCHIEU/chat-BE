package com.dienxoaychieu.chat;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import org.springframework.web.bind.annotation.RestController;

// Kiểm soát ranh giới Modular Monolith tự động bằng ArchUnit
@AnalyzeClasses(
        packages = "com.dienxoaychieu.chat",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ModuleArchitectureTest {

    private static final List<String> ALL_MODULES = List.of(
            "analytics", "audit", "auth", "message", "moderation", "notification", "room", "user"
    );

    @ArchTest
    static final ArchRule common_must_not_depend_on_modules_or_infrastructure =
            noClasses()
                    .that().resideInAPackage("..common..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..modules..", "..infrastructure..")
                    .because("Gói common chỉ chứa thành phần kỹ thuật dùng chung, không phụ thuộc nghiệp vụ hay hạ tầng");

    @ArchTest
    static final ArchRule domain_must_not_depend_on_api_or_infrastructure =
            noClasses()
                    .that().resideInAPackage("..modules.*.domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..modules.*.api..", "..modules.*.infrastructure..", "..infrastructure..")
                    .because("Tầng domain phải độc lập với tầng API và hạ tầng");

    @ArchTest
    static final ArchRule no_module_may_depend_on_audit_module =
            noClasses()
                    .that().resideInAPackage("..modules..")
                    .and().resideOutsideOfPackage("..modules.audit..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..modules.audit..")
                    .because("Module audit hoàn toàn thụ động lắng nghe common.event.AuditLogEvent");

    @ArchTest
    static final ArchRule analytics_must_not_depend_on_any_other_module =
            noClasses()
                    .that().resideInAPackage("..modules.analytics..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage(otherModulePackages("analytics"))
                    .because("Module analytics chỉ đọc DB qua JdbcClient, không gọi chéo module khác");

    @ArchTest
    static final ArchRule controllers_must_reside_in_user_or_admin_api_packages =
            classes()
                    .that().areAnnotatedWith(RestController.class)
                    .should().resideInAnyPackage("..api.user..", "..api.admin..")
                    .because("Mọi RestController phải phân tách rõ api.user hoặc api.admin để khớp GroupedOpenApi");

    @ArchTest
    static final ArchRule message_must_not_depend_on_other_modules_infrastructure =
            noClasses()
                    .that().resideInAPackage("..modules.message..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage(otherModuleInfraPackages("message"))
                    .because("Module phải giao tiếp với hạ tầng của module khác qua interface Port");

    @ArchTest
    static final ArchRule room_must_not_depend_on_other_modules_infrastructure =
            noClasses()
                    .that().resideInAPackage("..modules.room..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage(otherModuleInfraPackages("room"))
                    .because("Module room phải giao tiếp qua Port, không gọi trực tiếp infrastructure của module khác");

    @ArchTest
    static final ArchRule user_must_not_depend_on_other_modules_infrastructure =
            noClasses()
                    .that().resideInAPackage("..modules.user..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage(otherModuleInfraPackages("user"))
                    .because("Module user phải giao tiếp qua Port, không gọi trực tiếp infrastructure của module khác");

    private static String[] otherModulePackages(String currentModule) {
        return ALL_MODULES.stream()
                .filter(m -> !m.equals(currentModule))
                .map(m -> "..modules." + m + "..")
                .toArray(String[]::new);
    }

    private static String[] otherModuleInfraPackages(String currentModule) {
        return ALL_MODULES.stream()
                .filter(m -> !m.equals(currentModule))
                .map(m -> "..modules." + m + ".infrastructure..")
                .toArray(String[]::new);
    }
}
