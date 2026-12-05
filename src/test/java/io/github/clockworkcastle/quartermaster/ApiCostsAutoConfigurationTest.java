package io.github.clockworkcastle.quartermaster;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;

import io.github.clockworkcastle.quartermaster.model.AppSetting;

/** Show API Costs, a General setting every app gets (steward-offers): off unless switched on. */
class ApiCostsAutoConfigurationTest {

    final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ApiCostsAutoConfiguration.class));

    @Test
    void everyAppGetsShowApiCostsOffInTheGeneralCard() {
        runner.run(c -> {
            AppSetting s = c.getBean("showApiCostsSetting", AppSetting.class);
            assertThat(s.key()).isEqualTo("show-api-costs");
            assertThat(s.label()).isEqualTo("Show API Costs");
            assertThat(s.kind()).isEqualTo(AppSetting.Kind.ON_OFF);
            assertThat(s.defaults()).isEqualTo(List.of("off"));
            assertThat(s.general()).isTrue();
            assertThat(s.note()).startsWith("A small badge on each button that spends");
        });
    }

    @Test
    void anAppsOwnShowApiCostsIsKept() {
        runner.withUserConfiguration(Own.class).run(c -> {
            assertThat(c.getBeansOfType(AppSetting.class)).hasSize(1);
            assertThat(c.getBean("showApiCostsSetting", AppSetting.class).note()).isEqualTo("The app's own words.");
        });
    }

    /** An app's own (not @Configuration: other tests' component scans of this package mustn't pick it up). */
    static class Own {
        @Bean AppSetting showApiCostsSetting() {
            return AppSetting.onOff("show-api-costs", "Show API Costs", false, "The app's own words.");
        }
    }
}
