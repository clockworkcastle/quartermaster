package io.github.clockworkcastle.quartermaster;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import io.github.clockworkcastle.quartermaster.model.AppSetting;

/**
 * Show API Costs (steward-offers): a General setting, off unless switched on, that puts a small badge with Steward's
 * cost on each button marked data-action (core/js/cost-badges.js). An app that declares its own setting under this
 * bean name keeps it.
 */
@AutoConfiguration
public class ApiCostsAutoConfiguration {

    /** The setting: show-api-costs, off by default, in the General card. */
    public static final AppSetting SHOW_API_COSTS = AppSetting.onOff("show-api-costs", "Show API Costs", false,
            "A small badge on each button that spends an API's calls, with what it costs.").order(40);

    @Bean
    @ConditionalOnMissingBean(name = "showApiCostsSetting")
    public AppSetting showApiCostsSetting() {
        return SHOW_API_COSTS;
    }
}
