package com.sixteenhalves.orangeadmin.ntwk

import com.google.gson.annotations.SerializedName
import com.sixteenhalves.orangeadmin.domain.User
import com.sixteenhalves.orangeadmin.viewmodels.AuthLoginFlowData
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

data class AuthResponse(
    val token: String?,
    val refreshToken: String?,
    val user: User?
)

data class RefreshRequest(val refreshToken: String)

data class BranchDto(
    val id: String,
    val name: String,
    val code: String?,
    val location: String?,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class BranchStatsDto(
    @SerializedName("devices_count") val devicesCount: Int,
    @SerializedName("today_sales_cents") val todaySalesCents: Long
)

data class BranchDetailDto(
    val id: String,
    val name: String,
    val code: String?,
    val location: String?,
    @SerializedName("is_active") val isActive: Boolean = true,
    val stats: BranchStatsDto?
)

data class BranchCreateRequest(
    val name: String,
    val code: String?,
    val location: String?,
    val county: String?,
    val constituency: String?,
    val ward: String?
)

data class InventoryItemDto(
    val id: String,
    val name: String,
    val category: String?,
    val stock: Int,
    @SerializedName("is_low_stock") val isLowStock: Boolean,
    @SerializedName("price_cents") val priceCents: Long,
    @SerializedName("branch_id") val branchId: String?
)

data class InventoryItemRequest(
    @SerializedName("branch_id") val branchId: String,
    val name: String,
    @SerializedName("category_id") val categoryId: String?,
    @SerializedName("stock_quantity") val stockQuantity: Int,
    @SerializedName("price_cents") val priceCents: Long
)

data class DashboardStatsResponse(
    @SerializedName("total_sales_cents") val totalSalesCents: Long,
    val ordersCount: Int,
    @SerializedName("active_branches_count") val activeBranchesCount: Int
)

interface NetworkService {
    @GET("/api/user")
    suspend fun getUser(): Response<User?>

    @Multipart
    @PUT("/api/user")
    suspend fun updateUserProfile(
        @Part("name") name: String?,
        @Part("email") email: String?,
        @Part avatar: MultipartBody.Part?,
    ): Response<User?>

    @Multipart
    @POST("/api/register")
    suspend fun createUser(
        @Part("email") email: String,
        @Part("name") name: String,
        @Part("password") password: String,
        @Part("company_name") companyName: String,
        @Part("company_desc") companyDescription: String,
        @Part logo: MultipartBody.Part?,
    ): Response<User?>

    @POST("/api/login")
    suspend fun loginUser(
        @Body request: AuthLoginFlowData,
    ): Response<AuthResponse>

    @POST("/api/refresh-token")
    suspend fun refreshToken(
        @Body request: RefreshRequest
    ): Response<AuthResponse>

    @POST("/api/logout")
    suspend fun logoutUser(): Response<User?>

    @DELETE("/api/user")
    suspend fun deleteUser(): Response<Unit>

    @GET("/api/branches")
    suspend fun getBranches(): Response<List<BranchDto>>

    @POST("/api/branches")
    suspend fun createBranch(
        @Body request: BranchCreateRequest
    ): Response<BranchDto>

    @GET("/api/branches/{id}")
    suspend fun getBranchDetail(
        @Path("id") branchId: String
    ): Response<BranchDetailDto>

    @DELETE("/api/branches/{id}")
    suspend fun deleteBranch(
        @Path("id") branchId: String
    ): Response<Unit>

    @GET("/api/inventory")
    suspend fun getInventory(): Response<List<InventoryItemDto>>

    @POST("/api/inventory")
    suspend fun addInventoryItem(
        @Body request: InventoryItemRequest
    ): Response<InventoryItemDto>

    @PUT("/api/inventory/{id}")
    suspend fun updateInventoryItem(
        @Path("id") itemId: String,
        @Body request: InventoryItemRequest
    ): Response<InventoryItemDto>

    @GET("/api/dashboard/stats")
    suspend fun getDashboardStats(): Response<DashboardStatsResponse>
}
