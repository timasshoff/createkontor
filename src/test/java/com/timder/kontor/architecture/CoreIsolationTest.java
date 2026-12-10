package com.timder.kontor.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class CoreIsolationTest {

    private static final String MOD = "com.timder.kontor";
    private static final String CORE = MOD + ".core";

    private static final JavaClasses CORE_CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(CORE);

    @Test
    void coreDoesNotDependOnMinecraftOrOtherPlatformLibraries() {
        noClasses()
                .that()
                .resideInAPackage(CORE + "..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("net.minecraft..", "net.neoforged..", "com.simibubi..", "com.lowdragmc..")
                .check(CORE_CLASSES);
    }

    @Test
    void coreDoesNotDependOnTheRestOfTheMod() {
        noClasses()
                .that()
                .resideInAPackage(CORE + "..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        MOD, // the root package: CreateKontor, CreateKontorClient
                        MOD + ".game..",
                        MOD + ".client..",
                        MOD + ".data..",
                        MOD + ".config..",
                        MOD + ".registry..",
                        MOD + ".compat..",
                        MOD + ".util..")
                .check(CORE_CLASSES);
    }
}
