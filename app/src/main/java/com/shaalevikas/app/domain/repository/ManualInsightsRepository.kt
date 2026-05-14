package com.shaalevikas.app.domain.repository

import com.shaalevikas.app.domain.model.ManualInsight
import kotlinx.coroutines.flow.StateFlow

interface ManualInsightsRepository {
    val insights: StateFlow<List<ManualInsight>>
}
