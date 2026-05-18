package com.example.skillswap.data

object MockData {
    val currentUser = SkillSwapUser(
        id = "u1",
        fullName = "Aarav Sharma",
        email = "aarav@skillswap.com",
        bio = "Frontend developer offering React and learning public speaking.",
        location = "Kathmandu",
        rating = 4.8,
        badges = listOf("First Swap", "Helpful Mentor")
    )

    val adminUser = SkillSwapUser(
        id = "admin",
        fullName = "Skill Swap Admin",
        email = "admin@skillswap.com",
        role = "superadmin",
        bio = "Platform superadmin",
        location = "Remote",
        rating = 5.0
    )

    val users = listOf(
        currentUser,
        SkillSwapUser(
            id = "u2",
            fullName = "Maya Gurung",
            email = "maya@skillswap.com",
            bio = "Product designer offering Figma and learning React.",
            location = "Pokhara",
            rating = 4.9,
            badges = listOf("Consistent Learner")
        ),
        SkillSwapUser(
            id = "u3",
            fullName = "Nima Tamang",
            email = "nima@skillswap.com",
            bio = "Language mentor offering English conversation practice.",
            location = "Lalitpur",
            rating = 4.7
        ),
        adminUser
    )

    val categories = listOf(
        SkillCategory("c1", "Development", "Web, app and software engineering"),
        SkillCategory("c2", "Design", "UI, UX and product design"),
        SkillCategory("c3", "Business", "Presentation, sales and operations"),
        SkillCategory("c4", "Language", "Speaking, writing and translation"),
        SkillCategory("c5", "Music", "Instruments, singing and production"),
        SkillCategory("c6", "Fitness", "Sports, wellness and training")
    )

    val skills = listOf(
        Skill("s1", "u1", "Aarav Sharma", "React component architecture", "Reusable React dashboards, hooks, routes and API patterns.", "offered", "Development", "Advanced", listOf("react", "vite", "frontend")),
        Skill("s2", "u2", "Maya Gurung", "Figma landing page design", "Wireframes, product UI, spacing and design systems.", "offered", "Design", "Intermediate", listOf("figma", "ui", "design")),
        Skill("s3", "u3", "Nima Tamang", "English conversation", "Conversation fluency, interview practice and pronunciation.", "offered", "Language", "Advanced", listOf("english", "speaking")),
        Skill("s4", "u1", "Aarav Sharma", "Public speaking practice", "Presentation delivery, confidence and storytelling practice.", "wanted", "Business", "Beginner", listOf("speaking", "presentation")),
        Skill("s5", "u2", "Maya Gurung", "React basics", "Hooks, components, routing and API calls.", "wanted", "Development", "Beginner", listOf("react", "javascript"))
    )

    val requests = listOf(
        ExchangeRequest("r1", "Maya Gurung", "Aarav Sharma", "Can we swap Figma help for React basics?", "pending"),
        ExchangeRequest("r2", "Aarav Sharma", "Maya Gurung", "Happy to schedule two React sessions.", "accepted")
    )

    val sessions = listOf(
        LearningSession("ls1", "React basics with Maya", "Aug 04, 10:00 AM", 60, "scheduled"),
        LearningSession("ls2", "Figma layout critique", "Aug 06, 03:00 PM", 45, "scheduled")
    )

    val progress = listOf(
        LearningProgress("p1", "React basics", 65, "Completed components and props."),
        LearningProgress("p2", "Public speaking", 35, "Practiced opening pitch.")
    )

    val notifications = listOf(
        NotificationItem("n1", "New match found", "Maya wants React and offers Figma."),
        NotificationItem("n2", "Session reminder", "React basics starts tomorrow.")
    )
}
