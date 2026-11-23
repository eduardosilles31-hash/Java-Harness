package com.harness.template;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.harness.template", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule root_classes_should_not_access_repository_directly = noClasses()
            .that()
            .resideInAPackage("com.harness.template")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..repository..")
            .because("The root layer should only access the repository through the service");

    @ArchTest
    static final ArchRule domain_should_not_depend_on_service_or_repository = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..service..", "..repository..")
            .because("The domain should be independent of the service and repository layers");
}
