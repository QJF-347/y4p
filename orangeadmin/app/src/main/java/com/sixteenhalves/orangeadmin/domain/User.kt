package com.sixteenhalves.orangeadmin.domain

import com.google.gson.annotations.SerializedName

data class User(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val role: String? = null,
    @SerializedName("branch_ids") val branchIds: List<String>? = null,
    val avatar: String = "https://image-placeholder.net/img/400x400/613583/613583.png",
)

val User?.isOwner: Boolean
    get() = this?.role?.equals("OWNER", ignoreCase = true) == true
