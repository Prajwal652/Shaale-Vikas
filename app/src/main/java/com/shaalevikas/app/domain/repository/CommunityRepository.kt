package com.shaalevikas.app.domain.repository

import com.shaalevikas.app.domain.model.AppNotification
import com.shaalevikas.app.domain.model.Comment
import com.shaalevikas.app.domain.model.NeedCategory
import com.shaalevikas.app.domain.model.NeedStatus
import com.shaalevikas.app.domain.model.Pledge
import com.shaalevikas.app.domain.model.PledgeType
import com.shaalevikas.app.domain.model.PriorityLevel
import com.shaalevikas.app.domain.model.ProgressUpdate
import com.shaalevikas.app.domain.model.School
import com.shaalevikas.app.domain.model.SchoolNeed
import com.shaalevikas.app.domain.model.UserProfile
import com.shaalevikas.app.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

interface CommunityRepository {
    val schools: StateFlow<List<School>>
    val needs: StateFlow<List<SchoolNeed>>
    val pledges: StateFlow<List<Pledge>>
    val updates: StateFlow<List<ProgressUpdate>>
    val comments: StateFlow<List<Comment>>
    val notifications: StateFlow<List<AppNotification>>
    val profile: StateFlow<UserProfile>

    suspend fun updateProfile(name: String, phone: String, village: String, role: UserRole, schoolId: String)
    suspend fun addNeed(
        title: String,
        description: String,
        category: NeedCategory,
        estimatedCost: Long,
        priority: PriorityLevel,
        beforeImage: String?,
        schoolId: String
    )

    suspend fun deleteNeed(needId: String)
    suspend fun updateNeedProgress(needId: String, collectedAmount: Long, status: NeedStatus, afterImage: String?)
    suspend fun pledgeSupport(needId: String, type: PledgeType, amount: Long, note: String)
    suspend fun addComment(needId: String, message: String)
    suspend fun markNotificationRead(notificationId: String)
    suspend fun markAllNotificationsRead()
}
