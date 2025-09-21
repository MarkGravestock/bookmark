package com.markgravestock.bookmark;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import org.jmolecules.archunit.JMoleculesDddRules;
import org.jmolecules.archunit.JMoleculesArchitectureRules;

@AnalyzeClasses(packages = "com.markgravestock.bookmark", importOptions = ImportOption.DoNotIncludeTests.class)
public class ArchitectureTest {

    @ArchTest
    static final ArchRule dddRules = JMoleculesDddRules.all();

    @ArchTest
    static final ArchRule onionArchitectureRules = JMoleculesArchitectureRules.ensureOnionSimple();

    @ArchTest
    static final ArchRule domainShouldNotDependOnInfrastructure =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule domainShouldNotDependOnApplication =
        noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAPackage("..application..");

    @ArchTest
    static final ArchRule repositoriesShouldBeInterfaces =
        classes()
            .that().haveNameMatching(".*Repository")
            .should().beInterfaces();

    // Infrastructure CAN depend on Application - this is correct in hexagonal architecture
    // Infrastructure → Application → Domain is the proper dependency flow

    @ArchTest
    static final ArchRule applicationShouldNotDependOnInfrastructure =
        noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
            .because("Application layer should not depend on infrastructure details");

    @ArchTest
    static final ArchRule valueObjectsShouldBeImmutable =
        classes()
            .that().areAnnotatedWith(org.jmolecules.ddd.annotation.ValueObject.class)
            .should().haveOnlyFinalFields()
            .orShould().beRecords();
}