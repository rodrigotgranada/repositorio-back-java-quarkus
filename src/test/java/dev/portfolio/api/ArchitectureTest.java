package dev.portfolio.api;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.properties.CanBeAnnotated;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition;
import jakarta.persistence.Entity;
import jakarta.ws.rs.Path;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureTest {

    private static final JavaClasses MAIN_CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("dev.portfolio.api");

    @Test
    void shouldNeverImportSpringFrameworkPackages() {
        ArchRule rule = noClasses()
                .should().dependOnClassesThat().resideInAnyPackage("org.springframework..");
        rule.check(MAIN_CLASSES);
    }

    @Test
    void resourcesShouldNotAccessRepositoriesDirectly() {
        ArchRule rule = noClasses()
                .that().areAnnotatedWith(Path.class)
                .should().dependOnClassesThat().haveSimpleNameEndingWith("Repository");
        rule.check(MAIN_CLASSES);
    }

    @Test
    void servicesAndResourcesShouldNotReturnJpaEntities() {
        ArchRule rule = methods()
                .that().arePublic()
                .and().areDeclaredInClassesThat().resideInAPackage("..modules..")
                .and().areDeclaredInClassesThat().haveSimpleNameEndingWith("Service")
                .or().areDeclaredInClassesThat().haveSimpleNameEndingWith("Resource")
                .should().notHaveRawReturnType(CanBeAnnotated.Predicates.annotatedWith(Entity.class));
        rule.check(MAIN_CLASSES);
    }

    @Test
    void modulesShouldHaveNoCyclicDependencies() {
        SlicesRuleDefinition.slices()
                .matching("dev.portfolio.api.modules.(*)..")
                .should().beFreeOfCycles()
                .check(MAIN_CLASSES);
    }
}
