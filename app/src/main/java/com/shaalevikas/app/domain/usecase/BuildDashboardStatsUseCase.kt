package com.shaalevikas.app.domain.usecase

import com.shaalevikas.app.domain.model.DashboardStats
import com.shaalevikas.app.domain.model.NeedStatus
import com.shaalevikas.app.domain.model.Pledge
import com.shaalevikas.app.domain.model.School
import com.shaalevikas.app.domain.model.SchoolNeed
import javax.inject.Inject

class BuildDashboardStatsUseCase @Inject constructor() {
    operator fun invoke(
        needs: List<SchoolNeed>,
        pledges: List<Pledge>,
        schools: List<School>
    ): DashboardStats {
        val activeNeeds = needs.count { it.status != NeedStatus.COMPLETED }
        val completedNeeds = needs.count { it.status == NeedStatus.COMPLETED }
        return DashboardStats(
            activeNeeds = activeNeeds,
            completedNeeds = completedNeeds,
            totalEstimated = needs.sumOf { it.estimatedCost },
            totalCollected = needs.sumOf { it.collectedAmount },
            pledgeCount = pledges.size,
            volunteerHours = pledges.count { it.type.name == "VOLUNTEER" } * 4,
            studentsImpacted = schools.sumOf { it.students }
        )
    }
}
