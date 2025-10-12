package com.markgravestock.bookmark;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Generates architecture documentation using Spring Modulith.
 * Replaces custom DiagramGenerator with Spring Modulith's built-in capabilities.
 */
class ModulithDocumentationTest {

    @Test
    void generateModulithDocumentation() {
        var modules = ApplicationModules.of(BookmarkApplication.class).verify();

        new Documenter(modules)
            .writeModulesAsPlantUml()
            .writeIndividualModulesAsPlantUml()
            .writeModuleCanvases();
    }

    @Test
    void verifyModuleStructure() {
        ApplicationModules.of(BookmarkApplication.class).verify();
    }
}
