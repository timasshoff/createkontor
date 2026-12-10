package com.timder.kontor.game;

import com.timder.kontor.config.CompanyConfig;
import com.timder.kontor.config.EconomyConfig;
import com.timder.kontor.config.PropertyConfig;
import com.timder.kontor.core.company.CompanyParams;
import com.timder.kontor.core.company.legalform.LegalForms;
import com.timder.kontor.core.company.property.PropertyParams;
import com.timder.kontor.core.company.property.measurement.MeasurementGrid;
import com.timder.kontor.core.company.request.ReputationParams;
import com.timder.kontor.core.company.request.RequestParams;
import com.timder.kontor.core.economy.EconomyParams;
import com.timder.kontor.core.port.ParamsProvider;
import com.timder.kontor.data.KontorData;

public class KontorParams implements ParamsProvider {

    private static final KontorParams INSTANCE = new KontorParams();

    public static KontorParams get() {
        return INSTANCE;
    }

    @Override
    public CompanyParams company() {
        return CompanyConfig.toCompanyParams(new LegalForms(KontorData.getLegalFormDefinitions()));
    }

    @Override
    public EconomyParams economy() {
        return EconomyConfig.toEconomyParams();
    }

    @Override
    public ReputationParams reputation() {
        return EconomyConfig.toReputationParams();
    }

    @Override
    public RequestParams request() {
        return EconomyConfig.toRequestParams();
    }

    @Override
    public PropertyParams property() {
        return PropertyConfig.toPropertyParams();
    }

    @Override
    public MeasurementGrid measurementGrid() {
        return PropertyConfig.toMeasurementGrid();
    }
}
