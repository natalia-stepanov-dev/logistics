package io.github.natalia_stepanov_dev.logistics.planner;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.Product;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.RegisterShipment;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.Registration;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentApi;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentConflictException;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentRegistered;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.ShipmentStatus;
import io.github.natalia_stepanov_dev.logistics.planner.shipment.SourceChannel;
import org.junit.jupiter.api.Test;

class ArchitectureTests {

    private static final JavaClasses CLASSES = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages("io.github.natalia_stepanov_dev.logistics.planner");

    @Test
    void modulesHaveNoCycles() {
        slices().matching("io.github.natalia_stepanov_dev.logistics.planner.(*)..")
            .should().beFreeOfCycles()
            .check(CLASSES);
    }

    @Test
    void otherModulesUseOnlyShipmentApi() {
        noClasses().that().resideOutsideOfPackage("..planner.shipment..")
            .should().dependOnClassesThat(resideInAPackage("..planner.shipment..")
                .and(not(belongToAnyOf(ShipmentApi.class, RegisterShipment.class, Registration.class,
                    SourceChannel.class, Product.class, ShipmentConflictException.class,
                    ShipmentRegistered.class, ShipmentStatus.class))))
            .check(CLASSES);
    }

}
