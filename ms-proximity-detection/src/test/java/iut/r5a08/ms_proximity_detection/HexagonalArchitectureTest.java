package iut.r5a08.ms_proximity_detection;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

class HexagonalArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("iut.r5a08.ms_proximity_detection");

    @Test
    void le_domaine_ne_depend_d_aucun_framework_ni_adaptateur() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "org.apache.kafka..",
                        "com.fasterxml.jackson..", "tools.jackson..", "..adapters..")
                .check(classes);
    }

    @Test
    void les_adaptateurs_entrants_n_utilisent_pas_les_sortants() {
        noClasses().that().resideInAPackage("..adapters.api..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adapters.spi..")
                .check(classes);
    }

    @Test
    void les_classes_des_ports_domaine_sont_des_interfaces() {
        classes().that().resideInAPackage("..domain.port..")
                .should().beInterfaces()
                .check(classes);
    }
}