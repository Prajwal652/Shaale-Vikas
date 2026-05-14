package com.shaalevikas.app.data.repository

import com.shaalevikas.app.data.local.LocalDataProvider
import com.shaalevikas.app.domain.model.AppNotification
import com.shaalevikas.app.domain.model.Comment
import com.shaalevikas.app.domain.model.NeedCategory
import com.shaalevikas.app.domain.model.NeedStatus
import com.shaalevikas.app.domain.model.NotificationType
import com.shaalevikas.app.domain.model.Pledge
import com.shaalevikas.app.domain.model.PledgeType
import com.shaalevikas.app.domain.model.PriorityLevel
import com.shaalevikas.app.domain.model.ProgressUpdate
import com.shaalevikas.app.domain.model.School
import com.shaalevikas.app.domain.model.SchoolNeed
import com.shaalevikas.app.domain.model.UserProfile
import com.shaalevikas.app.domain.model.UserRole
import com.shaalevikas.app.domain.repository.CommunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import javax.inject.Inject

class LocalCommunityRepository @Inject constructor() : CommunityRepository {
    private val _schools = MutableStateFlow(LocalDataProvider.schools)
    private val _needs = MutableStateFlow(LocalDataProvider.needs)
    private val _pledges = MutableStateFlow(LocalDataProvider.pledges)
    private val _updates = MutableStateFlow(LocalDataProvider.updates)
    private val _comments = MutableStateFlow(LocalDataProvider.comments)
    private val _notifications = MutableStateFlow(LocalDataProvider.notifications)
    private val _profile = MutableStateFlow(LocalDataProvider.profile)

    override val schools: StateFlow<List<School>> = _schools.asStateFlow()
    override val needs: StateFlow<List<SchoolNeed>> = _needs.asStateFlow()
    override val pledges: StateFlow<List<Pledge>> = _pledges.asStateFlow()
    override val updates: StateFlow<List<ProgressUpdate>> = _updates.asStateFlow()
    override val comments: StateFlow<List<Comment>> = _comments.asStateFlow()
    override val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()
    override val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    override suspend fun updateProfile(
        name: String,
        phone: String,
        village: String,
        role: UserRole,
        schoolId: String
    ) {
        _profile.value = _profile.value.copy(
            name = name.ifBlank { "Community Supporter" },
            phone = phone,
            village = village.ifBlank { _schools.value.firstOrNull { it.id == schoolId }?.village.orEmpty() },
            role = role,
            schoolId = schoolId,
            supportedSchoolIds = (_profile.value.supportedSchoolIds + schoolId).distinct()
        )
    }

    override suspend fun addNeed(
        title: String,
        description: String,
        category: NeedCategory,
        estimatedCost: Long,
        priority: PriorityLevel,
        beforeImage: String?,
        schoolId: String
    ) {
        val need = SchoolNeed(
            id = "need_${UUID.randomUUID()}",
            schoolId = schoolId,
            title = title.ifBlank { category.label },
            description = description.ifBlank { "Community support requested for ${category.label.lowercase()}." },
            category = category,
            estimatedCost = estimatedCost.coerceAtLeast(1_000L),
            collectedAmount = 0L,
            priority = priority,
            beforeImage = beforeImage,
            afterImage = null,
            createdBy = _profile.value.name,
            timestamp = System.currentTimeMillis(),
            status = NeedStatus.ACTIVE
        )
        _needs.value = listOf(need) + _needs.value
        _updates.value = listOf(
            ProgressUpdate(
                id = "update_${UUID.randomUUID()}",
                needId = need.id,
                schoolId = need.schoolId,
                title = "New need published",
                description = "${need.title} is ready for community support.",
                timestamp = System.currentTimeMillis(),
                imageUrl = beforeImage,
                milestonePercent = 0
            )
        ) + _updates.value
        _notifications.value = listOf(
            AppNotification(
                id = "notification_${UUID.randomUUID()}",
                title = "New school need added",
                message = need.title,
                timestamp = System.currentTimeMillis(),
                type = NotificationType.NEW_NEED,
                read = false
            )
        ) + _notifications.value
    }

    override suspend fun deleteNeed(needId: String) {
        _needs.value = _needs.value.filterNot { it.id == needId }
        _pledges.value = _pledges.value.filterNot { it.needId == needId }
        _updates.value = _updates.value.filterNot { it.needId == needId }
        _comments.value = _comments.value.filterNot { it.needId == needId }
    }

    override suspend fun updateNeedProgress(
        needId: String,
        collectedAmount: Long,
        status: NeedStatus,
        afterImage: String?
    ) {
        val current = _needs.value.firstOrNull { it.id == needId } ?: return
        val updated = current.copy(
            collectedAmount = collectedAmount.coerceIn(0L, current.estimatedCost),
            status = status,
            afterImage = afterImage ?: current.afterImage
        )
        _needs.value = _needs.value.map { if (it.id == needId) updated else it }
        _updates.value = listOf(
            ProgressUpdate(
                id = "update_${UUID.randomUUID()}",
                needId = updated.id,
                schoolId = updated.schoolId,
                title = if (updated.status == NeedStatus.COMPLETED) "Need completed" else "Progress updated",
                description = "${updated.title} has reached ${updated.progressPercent}% support.",
                timestamp = System.currentTimeMillis(),
                imageUrl = updated.afterImage,
                milestonePercent = updated.progressPercent
            )
        ) + _updates.value
        _notifications.value = listOf(
            AppNotification(
                id = "notification_${UUID.randomUUID()}",
                title = if (updated.status == NeedStatus.COMPLETED) "Need completed" else "Milestone reached",
                message = "${updated.title} is now at ${updated.progressPercent}%.",
                timestamp = System.currentTimeMillis(),
                type = if (updated.status == NeedStatus.COMPLETED) NotificationType.COMPLETED else NotificationType.MILESTONE,
                read = false
            )
        ) + _notifications.value
    }

    override suspend fun pledgeSupport(needId: String, type: PledgeType, amount: Long, note: String) {
        val pledge = Pledge(
            id = "pledge_${UUID.randomUUID()}",
            needId = needId,
            supporterName = _profile.value.name,
            type = type,
            amount = amount.coerceAtLeast(0L),
            note = note.ifBlank { type.label },
            timestamp = System.currentTimeMillis(),
            fulfilled = false
        )
        _pledges.value = listOf(pledge) + _pledges.value
        val need = _needs.value.firstOrNull { it.id == needId } ?: return
        if (pledge.amount > 0L) {
            updateNeedProgress(
                needId = needId,
                collectedAmount = need.collectedAmount + pledge.amount,
                status = NeedStatus.IN_PROGRESS,
                afterImage = null
            )
        }
        _profile.value = _profile.value.copy(
            totalPledged = _profile.value.totalPledged + pledge.amount,
            volunteerHours = _profile.value.volunteerHours + if (type == PledgeType.VOLUNTEER) 4 else 0,
            supportedSchoolIds = (_profile.value.supportedSchoolIds + need.schoolId).distinct()
        )
    }

    override suspend fun addComment(needId: String, message: String) {
        if (message.isBlank()) return
        _comments.value = listOf(
            Comment(
                id = "comment_${UUID.randomUUID()}",
                needId = needId,
                author = _profile.value.name,
                message = message,
                timestamp = System.currentTimeMillis()
            )
        ) + _comments.value
    }

    override suspend fun markNotificationRead(notificationId: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(read = true) else it
        }
    }

    override suspend fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(read = true) }
    }
}
