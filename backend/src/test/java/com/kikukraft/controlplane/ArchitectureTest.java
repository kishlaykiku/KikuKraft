package com.kikukraft.controlplane;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

/** Enforces the dependency rules in docs/architecture/01-repository-structure.md. */
class ArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.kikukraft.controlplane");

    @Test
    void domainDependsOnNoOuterLayer() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..web..", "..application..", "..infrastructure..", "org.springframework..")
                .check(CLASSES);
    }

    @Test
    void applicationDependsOnNeitherWebNorInfrastructure() {
        noClasses().that().resideInAPackage("..controlplane..application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..controlplane..web..", "..controlplane..infrastructure..")
                .check(CLASSES);
    }

    @Test
    void webDoesNotUseInfrastructure() {
        noClasses().that().resideInAPackage("..controlplane..web..")
                .should().dependOnClassesThat().resideInAPackage("..controlplane..infrastructure..")
                .check(CLASSES);
    }

    @Test
    void identityUsesWorkspaceOnlyThroughItsApplicationLayer() {
        noClasses().that().resideInAPackage("..controlplane.identity..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..workspace.domain..", "..workspace.infrastructure..", "..workspace.web..")
                .check(CLASSES);
    }

    @Test
    void workspaceUsesIdentityOnlyThroughItsApplicationLayer() {
        noClasses().that().resideInAPackage("..controlplane.workspace..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..identity.domain..", "..identity.infrastructure..", "..identity.web..")
                .check(CLASSES);
    }

    @Test
    void sharedCodeDoesNotDependOnFeatures() {
        noClasses().that().resideInAPackage("..controlplane.shared..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..controlplane.identity..", "..controlplane.workspace..")
                .check(CLASSES);
    }
}
