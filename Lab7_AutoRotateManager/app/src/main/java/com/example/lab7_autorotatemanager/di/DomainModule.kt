package com.example.lab7_autorotatemanager.di

import com.example.lab7_autorotatemanager.domain.usecase.cloud.ReportStatusUseCase
import com.example.lab7_autorotatemanager.domain.usecase.cloud.SyncPendingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ClearHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.GetPeriodStatsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveStorageFullUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.SaveReadingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ManageRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ObserveRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.UpdateSettingsUseCase
import org.koin.dsl.module

/** Domain layer: use cases. They are stateless, so a new instance per injection is fine. */
val domainModule = module {
    factory { SaveReadingUseCase(get(), get()) }
    factory { ObserveHistoryUseCase(get()) }
    factory { GetPeriodStatsUseCase(get()) }
    factory { ClearHistoryUseCase(get()) }
    factory { ObserveStorageFullUseCase(get()) }
    factory { SyncPendingUseCase(get()) }
    factory { ReportStatusUseCase(get()) }
    factory { ObserveRulesUseCase(get()) }
    factory { ManageRulesUseCase(get()) }
    factory { ObserveSettingsUseCase(get()) }
    factory { UpdateSettingsUseCase(get()) }
}
