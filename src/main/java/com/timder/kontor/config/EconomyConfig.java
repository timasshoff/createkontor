package com.timder.kontor.config;

import com.timder.kontor.core.company.request.ReputationParams;
import com.timder.kontor.core.company.request.RequestParams;
import com.timder.kontor.core.economy.EconomyParams;
import com.timder.kontor.core.macro.MacroParams;
import com.timder.kontor.core.macro.PolicyRateParams;
import com.timder.kontor.core.macro.ProgressParams;
import com.timder.kontor.core.market.MarketDynamicsParams;
import com.timder.kontor.core.raw.PriceProcessParams;
import com.timder.kontor.core.value.ProcessCosts;
import com.timder.kontor.data.KontorData;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public class EconomyConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue MIN_CYCLE_LENGTH;
    public static final ModConfigSpec.IntValue MAX_CYCLE_LENGTH;
    public static final ModConfigSpec.DoubleValue MIN_AMPLITUDE;
    public static final ModConfigSpec.DoubleValue MAX_AMPLITUDE;
    public static final ModConfigSpec.DoubleValue NOISE_DECAY;
    public static final ModConfigSpec.DoubleValue NOISE_SCALE;
    public static final ModConfigSpec.DoubleValue MIN_INDEX;
    public static final ModConfigSpec.DoubleValue MAX_INDEX;
    public static final ModConfigSpec.DoubleValue TREND_PER_DAY;

    public static final ModConfigSpec.DoubleValue POLICY_BASE_RATE;
    public static final ModConfigSpec.DoubleValue POLICY_MIN_RATE;
    public static final ModConfigSpec.DoubleValue POLICY_MAX_RATE;
    public static final ModConfigSpec.IntValue POLICY_DECISION_INTERVAL_DAYS;
    public static final ModConfigSpec.DoubleValue POLICY_TARGET_SENSITIVITY;
    public static final ModConfigSpec.DoubleValue POLICY_SMALL_STEP;
    public static final ModConfigSpec.DoubleValue POLICY_LARGE_STEP;
    public static final ModConfigSpec.DoubleValue POLICY_SMALL_THRESHOLD;
    public static final ModConfigSpec.DoubleValue POLICY_LARGE_THRESHOLD;

    public static final ModConfigSpec.DoubleValue REPUTATION_ON_TIME_GAIN;
    public static final ModConfigSpec.DoubleValue REPUTATION_ON_TIME_URGENCY_FACTOR;
    public static final ModConfigSpec.DoubleValue REPUTATION_LATE_LOSS;
    public static final ModConfigSpec.DoubleValue REPUTATION_FAILURE_LOSS;
    public static final ModConfigSpec.DoubleValue REPUTATION_FOUNDER_PROTECTION_FACTOR;
    public static final ModConfigSpec.DoubleValue REPUTATION_DRIFT_PER_DAY;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> REQUEST_QUANTITY_STEPS;
    public static final ModConfigSpec.DoubleValue REQUEST_URGENCY_PROBABILITY;
    public static final ModConfigSpec.DoubleValue REQUEST_DEADLINE_URGENCY_FACTOR;
    public static final ModConfigSpec.DoubleValue REQUEST_PRICE_URGENCY_FACTOR;
    public static final ModConfigSpec.DoubleValue REQUEST_OFFER_DURATION_URGENCY_FACTOR;
    public static final ModConfigSpec.LongValue REQUEST_DEADLINE_BASE_TICKS;
    public static final ModConfigSpec.LongValue REQUEST_DEADLINE_FLOOR_TICKS;
    public static final ModConfigSpec.LongValue REQUEST_OFFER_DURATION_BASE_TICKS;
    public static final ModConfigSpec.DoubleValue REQUEST_GRACE_PERIOD_PORTION;
    public static final ModConfigSpec.DoubleValue REQUEST_QUANTITY_DISCOUNT_FLOOR;
    public static final ModConfigSpec.DoubleValue REQUEST_QUANTITY_DISCOUNT_PER_STEP;
    public static final ModConfigSpec.DoubleValue REQUEST_WALK_IN_PRICE_THRESHOLD;
    public static final ModConfigSpec.DoubleValue REQUEST_WALK_IN_REQUESTS_PER_DAY;

    public static final ModConfigSpec.DoubleValue DAILY_DECAY;
    public static final ModConfigSpec.DoubleValue PROGRESS_FLOOR;

    public static final ModConfigSpec.DoubleValue MEAN_REVERSION;
    public static final ModConfigSpec.DoubleValue PURCHASE_PRESSURE;
    public static final ModConfigSpec.DoubleValue MIN_FACTOR;
    public static final ModConfigSpec.DoubleValue MAX_FACTOR;

    public static final ModConfigSpec.DoubleValue DEFAULT_TARGET_UTILISATION;
    public static final ModConfigSpec.DoubleValue DEVIATION_DECAY;
    public static final ModConfigSpec.DoubleValue DEVIATION_STRENGTH;
    public static final ModConfigSpec.DoubleValue DEVIATION_BOUND;
    public static final ModConfigSpec.DoubleValue MAX_PRICE_FACTOR;
    public static final ModConfigSpec.DoubleValue MIN_COMPETITORS;
    public static final ModConfigSpec.DoubleValue MAX_COMPETITORS;
    public static final ModConfigSpec.DoubleValue COST_PASS_THROUGH;
    public static final ModConfigSpec.DoubleValue COST_PASS_THROUGH_DOWN;
    public static final ModConfigSpec.DoubleValue TRUST_THRESHOLD;
    public static final ModConfigSpec.DoubleValue TRUST_WIDTH;
    public static final ModConfigSpec.DoubleValue MAX_CUSTOMER_SHARE;

    public static final ModConfigSpec.DoubleValue DEMAND_SCALE;

    public static final ModConfigSpec.DoubleValue DEFAULT_PROCESS_COST;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Macroeconomic Cycle").push("macro");
        MIN_CYCLE_LENGTH = builder.comment("Shortest possible cycle in days")
                .defineInRange("minCycleLength", 40, 1, Integer.MAX_VALUE);
        MAX_CYCLE_LENGTH = builder.comment("Longest possible cycle in days")
                .defineInRange("maxCycleLength", 80, 1, Integer.MAX_VALUE);
        MIN_AMPLITUDE = builder.comment("Weakest possible amplitude")
                .defineInRange("minAmplitude", 0.08, 0.0, Double.MAX_VALUE);
        MAX_AMPLITUDE = builder.comment("Strongest possible amplitude")
                .defineInRange("maxAmplitude", 0.18, 0.0, Double.MAX_VALUE);
        NOISE_DECAY = builder.comment("How much noise from the previous day decays")
                .defineInRange("noiseDecay", 0.8, 0.0, 0.999999);
        NOISE_SCALE = builder.comment("How much noise gets added each day")
                .defineInRange("noiseScale", 0.01, 0.0, Double.MAX_VALUE);
        MIN_INDEX = builder.comment("Minimal cycle index").defineInRange("minIndex", 0.70, 1.0E-6, Double.MAX_VALUE);
        MAX_INDEX = builder.comment("Maximum cycle index").defineInRange("maxIndex", 1.30, 1.0E-6, Double.MAX_VALUE);
        TREND_PER_DAY =
                builder.comment("Long-term demand growth").defineInRange("trendPerDay", 0.0015, 0, Double.MAX_VALUE);
        builder.pop();

        builder.comment("Policy rate").push("policyRate");
        POLICY_BASE_RATE = builder.comment("Start rate and rate of a normal economy")
                .defineInRange("baseRate", 0.0020, 1.0E-6, 1.0);
        POLICY_MIN_RATE = builder.comment("Lowest possible policy rate").defineInRange("minRate", 0.0005, 1.0E-6, 1.0);
        POLICY_MAX_RATE = builder.comment("Highest possible policy rate").defineInRange("maxRate", 0.0050, 1.0E-6, 1.0);
        POLICY_DECISION_INTERVAL_DAYS = builder.comment("A decision is made every this many days")
                .defineInRange("decisionIntervalDays", 5, 1, Integer.MAX_VALUE);
        POLICY_TARGET_SENSITIVITY = builder.comment("How strongly the target rate reacts to the cycle index")
                .defineInRange("targetSensitivity", 2.0, 0.0, Double.MAX_VALUE);
        POLICY_SMALL_STEP = builder.comment("Step when the target is further away than smallThreshold")
                .defineInRange("smallStep", 0.0005, 1.0E-6, 1.0);
        POLICY_LARGE_STEP = builder.comment("Step when the target is further away than largeThreshold")
                .defineInRange("largeStep", 0.0010, 1.0E-6, 1.0);
        POLICY_SMALL_THRESHOLD = builder.comment("The rate stays if the target is at most this far away")
                .defineInRange("smallThreshold", 0.00025, 1.0E-6, 1.0);
        POLICY_LARGE_THRESHOLD = builder.comment("Large step if the target is further away than this")
                .defineInRange("largeThreshold", 0.0015, 1.0E-6, 1.0);
        builder.pop();

        builder.comment("Reputation changes from settled orders").push("reputation");
        REPUTATION_ON_TIME_GAIN = builder.comment("Base reputation gain for an order")
                .defineInRange("onTimeGain", 1.5, 0.0, Double.MAX_VALUE);
        REPUTATION_ON_TIME_URGENCY_FACTOR = builder.comment("Extra gain for urgent orders, as 1 + X * urgencyfactor")
                .defineInRange("onTimeUrgencyFactor", 0.5, 0.0, Double.MAX_VALUE);
        REPUTATION_LATE_LOSS = builder.comment("Base reputation loss for a late (grace period) order")
                .defineInRange("lateLoss", 1.0, 0.0, Double.MAX_VALUE);
        REPUTATION_FAILURE_LOSS = builder.comment("Base reputation loss for au unfulfilled order")
                .defineInRange("failureLoss", 4.0, 0.0, Double.MAX_VALUE);
        REPUTATION_FOUNDER_PROTECTION_FACTOR = builder.comment("Founders protection of reputation")
                .defineInRange("founderProtectionFactor", 0.5, 0.0, 1.0);
        REPUTATION_DRIFT_PER_DAY = builder.comment("Daily movement of a product's reputation back toward 50")
                .defineInRange("driftPerDay", 0.5, 0.0, 100.0);
        builder.pop();

        builder.comment("Requests").push("request");
        REQUEST_QUANTITY_STEPS = builder.comment("Quantity factors as 'factor:weight'")
                .defineList(
                        "quantitySteps",
                        List.of("1:15", "2:20", "3:30", "4:20", "6:15", "8:15", "12:10", "16:10", "32:8"),
                        () -> "1:1",
                        QuantityStepFormat::isValid);
        REQUEST_URGENCY_PROBABILITY = builder.comment("Probability that a request is urgent")
                .defineInRange("urgencyProbability", 0.25, 0.0, 1.0);
        REQUEST_DEADLINE_URGENCY_FACTOR = builder.comment(
                        "An urgent request has 1 - X * urgencyfactor of the normal deadline")
                .defineInRange("deadlineUrgencyFactor", 0.65, 0.0, 1.0);
        REQUEST_PRICE_URGENCY_FACTOR = builder.comment(
                        "An urgent request pays 1 + X * urgencyfactor of the normal price")
                .defineInRange("priceUrgencyFactor", 0.4, 0.0, Double.MAX_VALUE);
        REQUEST_OFFER_DURATION_URGENCY_FACTOR = builder.comment(
                        "An urgent request stays 1 + X * urgencyfactor of the normal time on the board")
                .defineInRange("offerDurationUrgencyFactor", 0.5, 0.0, 0.99);
        REQUEST_DEADLINE_BASE_TICKS = builder.comment("Base of the deadline in ticks")
                .defineInRange("deadlineBaseTicks", 3000, 1L, Long.MAX_VALUE);
        REQUEST_DEADLINE_FLOOR_TICKS =
                builder.comment("Minimum deadline").defineInRange("deadlineFloorTicks", 2400, 1L, Long.MAX_VALUE);
        REQUEST_OFFER_DURATION_BASE_TICKS = builder.comment("How many ticks a normal request stays on the board")
                .defineInRange("offerDurationBaseTicks", 6000, 100L, Long.MAX_VALUE);
        REQUEST_GRACE_PERIOD_PORTION = builder.comment("Portion of the deadline that is granted as grace period")
                .defineInRange("gracePeriodPortion", 0.1, 0.01, 0.99);
        REQUEST_QUANTITY_DISCOUNT_FLOOR = builder.comment("Lowest price factor of the quantity discount")
                .defineInRange("quantityDiscountFloor", 0.95, 0.01, 1.0);
        REQUEST_QUANTITY_DISCOUNT_PER_STEP = builder.comment("Discount per quantity factor above 1")
                .defineInRange("quantityDiscountPerStep", 0.005, 0.0, 1.0);
        REQUEST_WALK_IN_PRICE_THRESHOLD = builder.comment("Walk-In Price Threshold")
                .defineInRange("walkInPriceThreshold", 1.2, 1.0001, Double.MAX_VALUE);
        REQUEST_WALK_IN_REQUESTS_PER_DAY = builder.comment(
                        "Minimum number of requests per day guaranteed while the walk-in price threshold applies")
                .defineInRange("walkInRequestsPerDay", 2, 1.0E-6, Double.MAX_VALUE);
        builder.pop();

        builder.comment("Technical Progress").push("progress");
        DAILY_DECAY = builder.comment("How much processing costs sink every day")
                .defineInRange("dailyDecay", 0.002, 0.0, 0.999999);
        PROGRESS_FLOOR = builder.comment("Minimum processing costs").defineInRange("floor", 0.60, 1.0E-6, 1.0);
        builder.pop();

        builder.comment("Processing of raw material prices").push("priceProcess");
        MEAN_REVERSION = builder.comment("Daily reversion of a price back to its base")
                .defineInRange("meanReversion", 0.15, 1.0E-6, 1.0);
        PURCHASE_PRESSURE = builder.comment("How much a purchase influences the price")
                .defineInRange("purchasePressure", 0.10, 0.0, Double.MAX_VALUE);
        MIN_FACTOR = builder.comment("Floor relative to the base price")
                .defineInRange("minFactor", 0.3, 1.0E-6, Double.MAX_VALUE);
        MAX_FACTOR = builder.comment("Ceiling relative to the base price")
                .defineInRange("maxFactor", 4.0, 1.0E-6, Double.MAX_VALUE);
        builder.pop();

        builder.comment("Market Simulation").push("market");
        DEFAULT_TARGET_UTILISATION = builder.comment("Default target utilisation of competitors (fallback only)")
                .defineInRange("defaultTargetUtilisation", 0.80, 1.0E-6, 1.0);
        DEVIATION_DECAY = builder.comment(
                        "How much of the short-term price deviation survives from one trading tick to the next")
                .defineInRange("deviationDecay", 0.95, 0.0, 0.999999);
        DEVIATION_STRENGTH = builder.comment("How strongly a purchase moves the deviation")
                .defineInRange("deviationStrength", 0.063, 0.0, Double.MAX_VALUE);
        DEVIATION_BOUND =
                builder.comment("Max short-term deviation").defineInRange("deviationBound", 0.4, 1.0E-6, 0.999999);
        MAX_PRICE_FACTOR = builder.comment("Max daily price compared to reference cost")
                .defineInRange("maxPriceFactor", 2.5, 1.0001, Double.MAX_VALUE);
        MIN_COMPETITORS = builder.comment("Min simulated competitors of a market")
                .defineInRange("minCompetitors", 1.0, 1.0E-6, Double.MAX_VALUE);
        MAX_COMPETITORS = builder.comment("Max simulated competitors of a market")
                .defineInRange("maxCompetitors", 10.0, 1.0E-6, Double.MAX_VALUE);
        COST_PASS_THROUGH = builder.comment(
                        "How much of a rise of a product's reference cost is passed on to its price level")
                .defineInRange("costPassThrough", 0.5, 0.0, 1.0);
        COST_PASS_THROUGH_DOWN = builder.comment(
                        "How much of a fall of a product's reference cost is passed on to its price level")
                .defineInRange("costPassThroughDown", 0.3, 0.0, 1.0);
        TRUST_THRESHOLD = builder.comment("Price ratio below which customers start to distrust an offer as too cheap")
                .defineInRange("trustThreshold", 0.85, 0.0, 0.999999);
        TRUST_WIDTH = builder.comment(
                        "How quickly reputations falls when below the trust threshold (smaller = quicker)")
                .defineInRange("trustWidth", 0.2, 1.0E-6, Double.MAX_VALUE);
        MAX_CUSTOMER_SHARE = builder.comment("Largest share of a market's demand customers give to one single supplier")
                .defineInRange("maxCustomerShare", 0.7, 1.0E-6, 1.0);
        builder.pop();

        builder.comment("Demand").push("demand");
        DEMAND_SCALE = builder.comment(
                        "Factor applied to the demand of every market. Use this to scale demand for servers with more players / companies. Rule of thumb: The share of all player-companies in a market should never be above 70%.")
                .defineInRange("demandScale", 1.0, 0.01, 1000.0);
        builder.pop();

        builder.comment("Processing cost").push("processCosts");
        DEFAULT_PROCESS_COST = builder.comment("Fallback").defineInRange("defaultCost", 0.50, 0.0, Double.MAX_VALUE);
        builder.pop();

        SPEC = builder.build();
    }

    public static EconomyParams toEconomyParams() {
        return new EconomyParams(
                toMacroParams(),
                toProgressParams(),
                toPriceProcessParams(),
                toMarketDynamicsParams(),
                new ProcessCosts(KontorData.getProcessCosts(), DEFAULT_PROCESS_COST.get()),
                DEMAND_SCALE.get());
    }

    public static MacroParams toMacroParams() {
        return new MacroParams(
                MIN_CYCLE_LENGTH.get(),
                MAX_CYCLE_LENGTH.get(),
                MIN_AMPLITUDE.get(),
                MAX_AMPLITUDE.get(),
                NOISE_DECAY.get(),
                NOISE_SCALE.get(),
                MIN_INDEX.get(),
                MAX_INDEX.get(),
                TREND_PER_DAY.get(),
                toPolicyRateParams());
    }

    public static PolicyRateParams toPolicyRateParams() {
        return new PolicyRateParams(
                POLICY_BASE_RATE.get(),
                POLICY_MIN_RATE.get(),
                POLICY_MAX_RATE.get(),
                POLICY_DECISION_INTERVAL_DAYS.get(),
                POLICY_TARGET_SENSITIVITY.get(),
                POLICY_SMALL_STEP.get(),
                POLICY_LARGE_STEP.get(),
                POLICY_SMALL_THRESHOLD.get(),
                POLICY_LARGE_THRESHOLD.get());
    }

    public static ReputationParams toReputationParams() {
        return new ReputationParams(
                REPUTATION_ON_TIME_GAIN.get(),
                REPUTATION_ON_TIME_URGENCY_FACTOR.get(),
                REPUTATION_LATE_LOSS.get(),
                REPUTATION_FAILURE_LOSS.get(),
                REPUTATION_FOUNDER_PROTECTION_FACTOR.get(),
                REPUTATION_DRIFT_PER_DAY.get());
    }

    public static ProgressParams toProgressParams() {
        return new ProgressParams(DAILY_DECAY.get(), PROGRESS_FLOOR.get());
    }

    public static PriceProcessParams toPriceProcessParams() {
        return new PriceProcessParams(
                MEAN_REVERSION.get(), PURCHASE_PRESSURE.get(), MIN_FACTOR.get(), MAX_FACTOR.get());
    }

    public static MarketDynamicsParams toMarketDynamicsParams() {
        return new MarketDynamicsParams(
                DEVIATION_DECAY.get(),
                DEVIATION_STRENGTH.get(),
                DEVIATION_BOUND.get(),
                MAX_PRICE_FACTOR.get(),
                MIN_COMPETITORS.get(),
                MAX_COMPETITORS.get(),
                COST_PASS_THROUGH.get(),
                COST_PASS_THROUGH_DOWN.get(),
                TRUST_THRESHOLD.get(),
                TRUST_WIDTH.get(),
                MAX_CUSTOMER_SHARE.get());
    }

    public static RequestParams toRequestParams() {
        return new RequestParams(
                QuantityStepFormat.toSteps(REQUEST_QUANTITY_STEPS.get()),
                REQUEST_URGENCY_PROBABILITY.get(),
                REQUEST_DEADLINE_URGENCY_FACTOR.get(),
                REQUEST_PRICE_URGENCY_FACTOR.get(),
                REQUEST_OFFER_DURATION_URGENCY_FACTOR.get(),
                REQUEST_DEADLINE_BASE_TICKS.get(),
                REQUEST_DEADLINE_FLOOR_TICKS.get(),
                REQUEST_OFFER_DURATION_BASE_TICKS.get(),
                REQUEST_GRACE_PERIOD_PORTION.get(),
                REQUEST_QUANTITY_DISCOUNT_FLOOR.get(),
                REQUEST_QUANTITY_DISCOUNT_PER_STEP.get(),
                REQUEST_WALK_IN_PRICE_THRESHOLD.get(),
                REQUEST_WALK_IN_REQUESTS_PER_DAY.get());
    }
}
