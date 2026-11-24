package com.sixteenhalves.orangeadmin.domain

import com.google.gson.annotations.SerializedName

data class User(
    val id: String?,
    val email: String?,
    val name: String?,
    @SerializedName("company_name") val companyName: String?,
    @SerializedName("company_desc") val companyDesc: String?,
    val avatar: String?
)
