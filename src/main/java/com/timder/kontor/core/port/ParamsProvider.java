package com.timder.kontor.core.port;

import com.timder.kontor.core.company.CompanyParams;
import com.timder.kontor.core.company.property.PropertyParams;
import com.timder.kontor.core.company.property.measurement.MeasurementGrid;
import com.timder.kontor.core.company.request.ReputationParams;
import com.timder.kontor.core.company.request.RequestParams;
import com.timder.kontor.core.economy.EconomyParams;

public interface ParamsProvider {
    CompanyParams company();

    EconomyParams economy();

    ReputationParams reputation();

    RequestParams request();

    PropertyParams property();

    MeasurementGrid measurementGrid();
}
