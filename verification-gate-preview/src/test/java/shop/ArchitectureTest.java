package shop;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "shop")
class ArchitectureTest {
    @ArchTest
    static final ArchRule 도메인_의존_규칙 =
        noClasses().that()
            .resideInAPackage("..domain..")
            .should().dependOnClassesThat()
            .resideInAPackage("..infra..")
            .as("도메인은 인프라를 모른다");
}
