package com.pothan.personalfinance.data.local

import com.pothan.personalfinance.data.local.entity.TransactionType

data class DefaultCategory(
    val name: String,
    val type: TransactionType,
    val subcategories: List<String>
)

val defaultCategories = listOf(

    DefaultCategory(
        name = "Food",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Groceries",
            "Restaurant",
            "Fast Food",
            "Fruits & Vegetables",
            "Snacks",
            "Hostel Food",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Transport",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Petrol",
            "Bus",
            "Train",
            "Auto / Cab",
            "Parking",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Family",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Mother",
            "Brother",
            "Other Family"
        )
    ),

    DefaultCategory(
        name = "Bills & Utilities",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Electricity",
            "Water",
            "Internet",
            "Mobile",
            "Gas",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Housing",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Rent",
            "Maintenance",
            "Repairs",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Health",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Medicine",
            "Doctor",
            "Medical Tests",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Education",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Courses",
            "Books",
            "Exams",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Shopping",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Clothes",
            "Electronics",
            "Personal Items",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Entertainment",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Movies",
            "Games",
            "OTT",
            "Events",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Personal Care",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Haircut",
            "Grooming",
            "Cosmetics",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Financial",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Bank Charges",
            "Loan Payment",
            "Insurance",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Donations & Charity",
        type = TransactionType.EXPENSE,
        subcategories = listOf(
            "Temple / Religious",
            "NGO / Charity",
            "Person in Need",
            "Community",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Salary",
        type = TransactionType.INCOME,
        subcategories = listOf(
            "Primary Salary",
            "Bonus",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Freelance",
        type = TransactionType.INCOME,
        subcategories = listOf(
            "Project",
            "Service",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Interest",
        type = TransactionType.INCOME,
        subcategories = listOf(
            "Bank Interest",
            "FD / RD",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Gift",
        type = TransactionType.INCOME,
        subcategories = listOf(
            "Family",
            "Friends",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Refund",
        type = TransactionType.INCOME,
        subcategories = listOf(
            "Shopping Refund",
            "Other"
        )
    ),

    DefaultCategory(
        name = "Other Income",
        type = TransactionType.INCOME,
        subcategories = listOf(
            "Other"
        )
    )
)