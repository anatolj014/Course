package com.example.aplicationcourse.ui.theme.models

data class Course(
    val id: Int?,
    val title: String?,
    val description:String?  = "",
    val duration: Int?,
    val instructor: String?,
    val isActive: Boolean? = true,
    var hasLike: Boolean? = false,
    val text: String?,
    val price: String?,
    val publishDate: String?,
    val startDate: String?,
    val rate: String?,


)
