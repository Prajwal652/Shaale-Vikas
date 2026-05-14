package com.shaalevikas.app.data.local

import com.shaalevikas.app.domain.model.AppNotification
import com.shaalevikas.app.domain.model.Comment
import com.shaalevikas.app.domain.model.ManualInsight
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

object LocalDataProvider {
    private const val NOW = 1778198400000L
    private const val DAY = 86_400_000L

    val schools = listOf(
        School(
            id = "school_hulikere",
            name = "Government Higher Primary School Hulikere",
            village = "Hulikere",
            district = "Mandya",
            story = "A 62-year-old school serving farming families and first-generation learners.",
            students = 286,
            teachers = 11,
            impactScore = 94
        ),
        School(
            id = "school_malavalli",
            name = "Model Rural School Malavalli",
            village = "Malavalli",
            district = "Mandya",
            story = "A fast-growing school with strong alumni support and a rising girls' sports program.",
            students = 412,
            teachers = 16,
            impactScore = 91
        ),
        School(
            id = "school_kadur",
            name = "Kadur Panchayat School",
            village = "Kadur",
            district = "Chikkamagaluru",
            story = "A hill-side school focused on safe classrooms, clean water, and digital learning access.",
            students = 198,
            teachers = 8,
            impactScore = 88
        )
    )

    val profile = UserProfile(
        id = "manual-user",
        name = "Community Supporter",
        role = UserRole.SUPPORTER,
        schoolId = "school_hulikere",
        phone = "",
        village = "Hulikere",
        totalPledged = 32_500L,
        volunteerHours = 18,
        supportedSchoolIds = listOf("school_hulikere", "school_malavalli"),
        badges = listOf("Early Supporter", "Classroom Champion", "Volunteer Builder")
    )

    val needs = listOf(
        SchoolNeed(
            id = "need_classroom_roof",
            schoolId = "school_hulikere",
            title = "Repair leaking roof above Class 5",
            description = "Monsoon seepage has damaged the ceiling above Class 5. The room needs waterproofing, tile replacement, and safe electrical checks before the next rainy spell.",
            category = NeedCategory.ROOF_REPAIR,
            estimatedCost = 185_000L,
            collectedAmount = 118_000L,
            priority = PriorityLevel.URGENT,
            beforeImage = null,
            afterImage = null,
            createdBy = "Headmaster Ramesh",
            timestamp = NOW - DAY,
            status = NeedStatus.IN_PROGRESS
        ),
        SchoolNeed(
            id = "need_benches",
            schoolId = "school_hulikere",
            title = "New benches for two classrooms",
            description = "Seventy-six students currently share older desks. The school needs durable dual desks with writing support for Classes 6 and 7.",
            category = NeedCategory.BENCHES_DESKS,
            estimatedCost = 92_000L,
            collectedAmount = 46_500L,
            priority = PriorityLevel.HIGH,
            beforeImage = null,
            afterImage = null,
            createdBy = "SDMC Committee",
            timestamp = NOW - (DAY * 3),
            status = NeedStatus.ACTIVE
        ),
        SchoolNeed(
            id = "need_water",
            schoolId = "school_malavalli",
            title = "Drinking water purifier renewal",
            description = "The drinking water unit needs filter replacement, pipe cleaning, and a protective enclosure so children have reliable safe water.",
            category = NeedCategory.DRINKING_WATER,
            estimatedCost = 58_000L,
            collectedAmount = 58_000L,
            priority = PriorityLevel.HIGH,
            beforeImage = null,
            afterImage = null,
            createdBy = "Headmistress Kavitha",
            timestamp = NOW - (DAY * 8),
            status = NeedStatus.COMPLETED
        ),
        SchoolNeed(
            id = "need_smart_class",
            schoolId = "school_kadur",
            title = "Smart classroom display setup",
            description = "A shared smart display, power stabilizer, and wall mount will help teachers run digital science and Kannada lessons with prepared materials.",
            category = NeedCategory.SMART_CLASSROOM,
            estimatedCost = 144_000L,
            collectedAmount = 66_000L,
            priority = PriorityLevel.MEDIUM,
            beforeImage = null,
            afterImage = null,
            createdBy = "Teacher Collective",
            timestamp = NOW - (DAY * 5),
            status = NeedStatus.ACTIVE
        ),
        SchoolNeed(
            id = "need_toilets",
            schoolId = "school_hulikere",
            title = "Toilet block lighting and doors",
            description = "The girls' toilet block needs new doors, safer lighting, and basic repairs to improve privacy and daily attendance confidence.",
            category = NeedCategory.TOILETS,
            estimatedCost = 74_000L,
            collectedAmount = 20_000L,
            priority = PriorityLevel.URGENT,
            beforeImage = null,
            afterImage = null,
            createdBy = "School Development Committee",
            timestamp = NOW - (DAY * 2),
            status = NeedStatus.ACTIVE
        )
    )

    val pledges = listOf(
        Pledge("pledge_1", "need_classroom_roof", "Nandini S", PledgeType.FUNDS, 25_000L, "For waterproofing material.", NOW - 7_200_000L, true),
        Pledge("pledge_2", "need_classroom_roof", "Hulikere Alumni 2008", PledgeType.MATERIALS, 40_000L, "Tiles and labor support.", NOW - 5_400_000L, false),
        Pledge("pledge_3", "need_benches", "Prakash M", PledgeType.FUNDS, 12_500L, "For bench frames.", NOW - DAY, true),
        Pledge("pledge_4", "need_toilets", "Local Youth Group", PledgeType.VOLUNTEER, 0L, "Weekend painting and cleaning.", NOW - 10_800_000L, false),
        Pledge("pledge_5", "need_smart_class", "Kadur Alumni Circle", PledgeType.FUNDS, 18_000L, "Digital learning support.", NOW - (DAY * 2), true)
    )

    val updates = listOf(
        ProgressUpdate(
            id = "update_roof_1",
            needId = "need_classroom_roof",
            schoolId = "school_hulikere",
            title = "Roof material estimate finalized",
            description = "Local contractors completed measurements and gave a reduced community rate for tile replacement and waterproofing.",
            timestamp = NOW - 3_600_000L,
            imageUrl = null,
            milestonePercent = 64
        ),
        ProgressUpdate(
            id = "update_water_done",
            needId = "need_water",
            schoolId = "school_malavalli",
            title = "Water purifier is active again",
            description = "The renewed filter system is serving drinking water to all primary classes. The school will track monthly cleaning.",
            timestamp = NOW - (DAY * 2),
            imageUrl = null,
            milestonePercent = 100
        ),
        ProgressUpdate(
            id = "update_benches",
            needId = "need_benches",
            schoolId = "school_hulikere",
            title = "First batch of desks sponsored",
            description = "Twelve dual desks have been pledged by alumni, enough to seat twenty-four children in Class 6.",
            timestamp = NOW - (DAY * 2) - 4_000_000L,
            imageUrl = null,
            milestonePercent = 51
        )
    )

    val comments = listOf(
        Comment("comment_1", "need_classroom_roof", "Lakshmi Teacher", "Class 5 children shifted safely while the work is planned.", NOW - 2_400_000L),
        Comment("comment_2", "need_classroom_roof", "Alumni Group", "We can help compare local vendor rates this weekend.", NOW - 1_200_000L),
        Comment("comment_3", "need_benches", "Ravi Kumar", "Please add the exact desk count needed per classroom.", NOW - (DAY * 2))
    )

    val notifications = listOf(
        AppNotification(
            id = "notification_1",
            title = "Urgent roof repair needs support",
            message = "Class 5 roof repair reached 64% and needs final material support.",
            timestamp = NOW - 1_800_000L,
            type = NotificationType.MILESTONE,
            read = false
        ),
        AppNotification(
            id = "notification_2",
            title = "Water purifier completed",
            message = "Malavalli school completed the purifier renewal with full community support.",
            timestamp = NOW - (DAY * 2),
            type = NotificationType.COMPLETED,
            read = false
        ),
        AppNotification(
            id = "notification_3",
            title = "New toilet block repair listed",
            message = "Lighting and door repairs have been added as an urgent school need.",
            timestamp = NOW - (DAY * 2) - 1_000_000L,
            type = NotificationType.NEW_NEED,
            read = true
        )
    )

    val manualInsights = listOf(
        ManualInsight(
            id = "insight_safety",
            title = "Prioritize safety before beautification",
            category = "Repair Planning",
            description = "Roof leaks, electrical exposure, unsafe toilet blocks, and drinking water risks should receive first action because they directly affect daily attendance.",
            actionSteps = listOf(
                "Mark safety-related needs as urgent.",
                "Collect two local estimates before pledges are finalized.",
                "Post a weekly progress note until the risk is closed."
            ),
            impactSummary = "Clear safety priorities build trust and help supporters understand why the request matters now.",
            priorityScore = 98
        ),
        ManualInsight(
            id = "insight_campaign",
            title = "Use short campaign stories",
            category = "Community Engagement",
            description = "Each campaign should explain the affected class, current problem, exact cost, and visible student benefit in four short paragraphs.",
            actionSteps = listOf(
                "Start with the classroom or student group affected.",
                "Show the cost split for materials and labor.",
                "End with the learning outcome after repair."
            ),
            impactSummary = "Specific stories make alumni support feel concrete and accountable.",
            priorityScore = 91
        ),
        ManualInsight(
            id = "insight_updates",
            title = "Post milestone updates at 25, 50, 75, and 100 percent",
            category = "Transparency",
            description = "Milestone-based updates reduce doubt and give supporters a reason to return, share, and invite others.",
            actionSteps = listOf(
                "Attach one progress photo when available.",
                "Thank supporters by group rather than exposing private details.",
                "Mention the next practical step."
            ),
            impactSummary = "Regular updates turn a one-time pledge into a long-term school relationship.",
            priorityScore = 87
        )
    )
}
