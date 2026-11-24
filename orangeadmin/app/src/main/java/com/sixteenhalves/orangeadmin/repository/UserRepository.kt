package com.sixteenhalves.orangeadmin.repository

import com.sixteenhalves.orangeadmin.domain.User
import com.sixteenhalves.orangeadmin.ntwk.BranchCreateRequest
import com.sixteenhalves.orangeadmin.ntwk.BranchDetailDto
import com.sixteenhalves.orangeadmin.ntwk.BranchDto
import com.sixteenhalves.orangeadmin.ntwk.DashboardStatsResponse
import com.sixteenhalves.orangeadmin.ntwk.InventoryItemDto
import com.sixteenhalves.orangeadmin.ntwk.InventoryItemRequest
import com.sixteenhalves.orangeadmin.viewmodels.AuthLoginFlowData
import okhttp3.MultipartBody

interface UserRepository {
    suspend fun getUser(): Result<User?>

    suspend fun updateUserProfile(
        name: String?,
        email: String?,
        avatar: MultipartBody.Part?,
    ): Result<User?>

    suspend fun createUser(
        email: String,
        name: String,
        password: String,
        companyName: String,
        companyDescription: String,
        logo: MultipartBody.Part?,
    ): Result<User?>

    suspend fun loginUser(request: AuthLoginFlowData): Result<User?>

    suspend fun logoutUser(): Result<User?>

    suspend fun deleteAccount(): Result<Unit>

    suspend fun getBranches(): Result<List<BranchDto>>

    suspend fun createBranch(request: BranchCreateRequest): Result<BranchDto>

    suspend fun getBranchDetail(branchId: String): Result<BranchDetailDto>

    suspend fun deleteBranch(branchId: String): Result<Unit>

    suspend fun getInventory(): Result<List<InventoryItemDto>>

    suspend fun addInventoryItem(request: InventoryItemRequest): Result<InventoryItemDto>

    suspend fun updateInventoryItem(itemId: String, request: InventoryItemRequest): Result<InventoryItemDto>

    suspend fun getDashboardStats(): Result<DashboardStatsResponse>
}
