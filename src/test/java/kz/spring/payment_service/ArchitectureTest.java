package kz.spring.payment_service;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.base.DescribedPredicate;
import kz.spring.payment_service.storage.PaymentStorage;
import kz.spring.payment_service.web.v1.PaymentV1Controller;
import kz.spring.payment_service.web.v2.PaymentV2Controller;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.assertj.core.api.Assertions.*;

/** Fitness functions: each rule runs as an independent JUnit test. */
class ArchitectureTest {
    private static JavaClasses production;
    private static final String BASE = "kz.spring.payment_service";

    private static final ArchRule STORAGE_RULE = classes()
        .that().resideInAPackage("..storage..")
        .should().onlyBeAccessed().byAnyPackage("..storage..", "..service..");

    @BeforeAll
    static void importProductionClasses() {
        production = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(BASE);
        // Do not silently pass when a package was accidentally removed or renamed.
        assertThat(production.get(PaymentV1Controller.class).getPackageName()).isEqualTo(BASE + ".web.v1");
        assertThat(production.get(PaymentV2Controller.class).getPackageName()).isEqualTo(BASE + ".web.v2");
    }

    @Test void storageOnlyService() { STORAGE_RULE.check(production); }

    @Test void noCycles() {
        slices().matching(BASE + ".(*)..").should().beFreeOfCycles().check(production);
    }

    @Test void controllersReturnDto() {
        methods().that().areDeclaredInClassesThat().areAnnotatedWith(RestController.class)
            .and().arePublic().should().notHaveRawReturnType(
                DescribedPredicate.describe("domain model", c -> c.getPackageName().contains(".domain")))
            .check(production);
        // Also inspect generic return types, e.g. List<Payment> and ResponseEntity<Payment>.
        for (var controller : production) {
            if (!controller.isAnnotatedWith(RestController.class)) continue;
            for (var method : controller.getMethods()) {
                if (method.getModifiers().contains(com.tngtech.archunit.core.domain.JavaModifier.PUBLIC)) {
                    assertThat(method.getReturnType().getName()).as(method.getFullName())
                        .doesNotContain(BASE + ".domain.");
                }
            }
        }
    }

    @Test void controllerNaming() {
        classes().that().areAnnotatedWith(RestController.class)
            .should().haveSimpleNameEndingWith("Controller").andShould().resideInAPackage("..web..")
            .check(production);
    }

    @Test void v1Independent() {
        noClasses().that().resideInAPackage("..web.v1..")
            .should().dependOnClassesThat().resideInAPackage("..web.v2..").check(production);
    }

    @Test void v2Independent() {
        noClasses().that().resideInAPackage("..web.v2..")
            .should().dependOnClassesThat().resideInAPackage("..web.v1..").check(production);
    }

    @Test void serviceOnlyWeb() {
        classes().that().resideInAPackage("..service..")
            .should().onlyBeAccessed().byAnyPackage("..service..", "..web..").check(production);
    }

    @Test void serviceDoesNotDependOnWeb() {
        noClasses().that().resideInAPackage("..service..")
            .should().dependOnClassesThat().resideInAPackage("..web..").check(production);
    }

    @Test void webNotAccessedByOtherLayers() {
        classes().that().resideInAPackage("..web..")
            .should().onlyBeAccessed().byAnyPackage("..web..").check(production);
    }

    @Test void detectsIllegalStorageAccess() {
        // Isolated negative fixture: never import this test class into production rules.
        JavaClasses broken = new ClassFileImporter().importClasses(PaymentStorage.class, IllegalStorageAccess.class);
        assertThatThrownBy(() -> STORAGE_RULE.check(broken))
            .isInstanceOf(AssertionError.class).hasMessageContaining("IllegalStorageAccess");
    }

    static class IllegalStorageAccess {
        void bad(PaymentStorage storage) { storage.get(1); }
    }
}
