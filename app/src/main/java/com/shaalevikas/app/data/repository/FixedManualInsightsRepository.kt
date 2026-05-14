package com.shaalevikas.app.data.repository

import com.shaalevikas.app.data.local.LocalDataProvider
import com.shaalevikas.app.domain.model.ManualInsight
import com.shaalevikas.app.domain.repository.ManualInsightsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class FixedManualInsightsRepository @Inject constructor() : ManualInsightsRepository {
    private val _insights = MutableStateFlow(LocalDataProvider.manualInsights)
    override val insights: StateFlow<List<ManualInsight>> = _insights.asStateFlow()
}
