package com.shaalevikas.utils

import com.shaalevikas.models.GalleryItem
import com.shaalevikas.models.Need
import com.shaalevikas.models.NotificationItem
import com.shaalevikas.models.Pledge
import com.shaalevikas.models.Supporter
import com.shaalevikas.models.TimelineUpdate

object DummyData {
    private const val DAY = 24L * 60L * 60L * 1000L

    val needs = listOf(
        Need(
            id = "demo-classroom",
            title = "Repair two monsoon-damaged classrooms",
            description = "Ceiling plaster and wall paint need urgent repair before the next academic term. The work includes waterproofing, fresh paint, and minor electrical cleanup.",
            estimatedCost = 85000.0,
            currentPledged = 52000.0,
            progress = 61,
            category = "Classrooms",
            deadline = System.currentTimeMillis() + 18 * DAY,
            pledgeCount = 14
        ),
        Need(
            id = "demo-benches",
            title = "New benches for grades 6 and 7",
            description = "Students currently share old desks. The school needs 24 durable dual-seater benches for two middle-school classrooms.",
            estimatedCost = 72000.0,
            currentPledged = 28800.0,
            progress = 40,
            category = "Furniture",
            deadline = System.currentTimeMillis() + 36 * DAY,
            pledgeCount = 9
        ),
        Need(
            id = "demo-toilets",
            title = "Girls toilet renovation",
            description = "Renovate sanitation block with water connection, door repairs, tiling, and handwash station.",
            estimatedCost = 125000.0,
            currentPledged = 94000.0,
            progress = 75,
            category = "Sanitation",
            deadline = System.currentTimeMillis() + 9 * DAY,
            pledgeCount = 21
        ),
        Need(
            id = "demo-library",
            title = "Library corner and Kannada-English books",
            description = "Create a reading corner with shelves, mats, and a starter set of story books and reference books.",
            estimatedCost = 43000.0,
            currentPledged = 18000.0,
            progress = 42,
            category = "Books",
            deadline = System.currentTimeMillis() + 50 * DAY,
            pledgeCount = 7
        )
    )

    val supporters = listOf(
        Supporter(id = "s1", name = "Ananya Rao", contributionDetails = "Classroom repair fund", totalContribution = 28000.0, badge = "Gold Alumni"),
        Supporter(id = "s2", name = "Vikas Gowda", contributionDetails = "12 benches pledged", totalContribution = 24000.0, badge = "Builder"),
        Supporter(id = "s3", name = "Meera Hegde", contributionDetails = "Library books", totalContribution = 15500.0, badge = "Knowledge Partner"),
        Supporter(id = "s4", name = "Rural Roots Trust", contributionDetails = "Sanitation materials", totalContribution = 42000.0, badge = "Impact Partner")
    )

    val pledges = listOf(
        Pledge(id = "p1", name = "Ananya Rao", supportType = "Funds", amount = 10000.0, quantity = 1),
        Pledge(id = "p2", name = "Meera Hegde", supportType = "Books", amount = 6500.0, quantity = 80),
        Pledge(id = "p3", name = "Vikas Gowda", supportType = "Materials", amount = 18000.0, quantity = 12)
    )

    val gallery = listOf(
        GalleryItem(id = "g1", description = "Primary classroom painted and repaired"),
        GalleryItem(id = "g2", description = "New fans and lights installed in high-school block"),
        GalleryItem(id = "g3", description = "Library corner opened for morning reading hour"),
        GalleryItem(id = "g4", description = "Handwash station added near sanitation block")
    )

    val notifications = listOf(
        NotificationItem(id = "n1", title = "Classroom repair reached 60%", message = "Alumni support helped complete waterproofing work.", type = "Progress"),
        NotificationItem(id = "n2", title = "Toilet renovation deadline soon", message = "9 days left to close the remaining pledge gap.", type = "Reminder"),
        NotificationItem(id = "n3", title = "Library corner completed", message = "Students can now access the reading corner after assembly.", type = "Completed")
    )

    fun timelineFor(need: Need) = listOf(
        TimelineUpdate(title = "Need posted", message = "${need.category} request published by school admin.", timestamp = need.createdAt),
        TimelineUpdate(title = "Alumni pledges started", message = "${need.pledgeCount} supporters have contributed so far."),
        TimelineUpdate(title = "Progress update", message = "Project currently stands at ${need.progress}% completion.")
    )
}
