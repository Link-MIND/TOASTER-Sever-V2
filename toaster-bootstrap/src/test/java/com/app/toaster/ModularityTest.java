package com.app.toaster;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * 모듈 경계 검사. 다른 모듈의 내부 패키지(domain, application, adapter)를 import 하면 실패한다.
 * 모듈끼리는 base 패키지에 둔 공개 타입(예: identity.UserWithdrawn)으로만 대화한다.
 */
class ModularityTest {

    /**
     * toaster-api 의 testFixtures(ControllerTest, Fixtures …)는 jar 로 클래스패스에 올라와 테스트 코드로 걸러지지 않는다.
     * 앱 코드가 아니므로 검사에서 뺀다.
     */
    private static boolean isTestFixture(String location) {
        return location.contains("test-fixtures") || location.contains("/testFixtures/");
    }

    private static final DescribedPredicate<JavaClass> TEST_FIXTURES = DescribedPredicate.describe("test fixtures",
            c -> c.getSource().map(source -> isTestFixture(source.getUri().toString())).orElse(false));

    @Test
    void verifyModuleBoundaries() {
        ApplicationModules.of(ToasterApplication.class, TEST_FIXTURES).verify();
    }

    /**
     * identity / link / collection 의 유스케이스·도메인은 legacy 모듈만 쓰도록 named interface 로 열었다.
     * Modulith 는 named interface 를 모든 모듈에 열어 주므로, legacy 외에는 쓰지 못하게 따로 막는다.
     */
    @Test
    void onlyLegacyUsesOtherModulesInternals() {
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .withImportOption(location -> !isTestFixture(location.toString()))
                .importPackages("com.app.toaster");
        for (String module : List.of("identity", "link", "collection")) {
            String base = "com.app.toaster." + module;
            noClasses().that().resideOutsideOfPackages(base + "..", "com.app.toaster.legacy..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            base + ".application..", base + ".domain..", base + ".adapter..")
                    .because("다른 모듈은 " + module + " 의 base 패키지 공개 API 만 쓴다 (legacy 만 예외)")
                    .check(classes);
        }
    }
}
