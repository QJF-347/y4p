package com.sixteenhalves.orangeadmin.repository

import com.sixteenhalves.orangeadmin.domain.User
import com.sixteenhalves.orangeadmin.ntwk.BranchCreateRequest
import com.sixteenhalves.orangeadmin.ntwk.BranchDetailDto
import com.sixteenhalves.orangeadmin.ntwk.BranchDto
import com.sixteenhalves.orangeadmin.ntwk.DashboardStatsResponse
import com.sixteenhalves.orangeadmin.ntwk.InventoryItemDto
import com.sixteenhalves.orangeadmin.ntwk.InventoryItemRequest
import com.sixteenhalves.orangeadmin.ntwk.NetworkService
import com.sixteenhalves.orangeadmin.viewmodels.AuthLoginFlowData
import okhttp3.MultipartBody
import javax.inject.Inject

class UserRepositoryImpl
    @Inject
    constructor(
        private val networkService: NetworkService,
    ) : UserRepository {
        override suspend fun getUser(): Result<User?> =
            try {
                val response = networkService.getUser()
                if (response.isSuccessful) {
                    Result.success(response.body())
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun updateUserProfile(
            name: String?,
            email: String?,
            avatar: MultipartBody.Part?,
        ): Result<User?> =
            try {
                val response = networkService.updateUserProfile(name, email, avatar)
                if (response.isSuccessful) {
                    Result.success(response.body())
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun createUser(
            email: String,
            name: String,
            password: String,
            companyName: String,
            companyDescription: String,
            logo: MultipartBody.Part?,
        ): Result<User?> =
            try {
                val response =
                    networkService.createUser(
                        email,
                        name,
                        password,
                        companyName,
                        companyDescription,
                        logo,
                    )
                if (response.isSuccessful) {
                    Result.success(response.body())
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun loginUser(request: AuthLoginFlowData): Result<User?> =
            try {
                val response = networkService.loginUser(request)
                if (response.isSuccessful) {
                    Result.success(response.body()?.user)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun logoutUser(): Result<User?> =
            try {
                val response = networkService.logoutUser()
                if (response.isSuccessful) {
                    Result.success(response.body())
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun deleteAccount(): Result<Unit> =
            try {
                val response = networkService.deleteUser()
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun getBranches(): Result<List<BranchDto>> =
            try {
                val response = networkService.getBranches()
                if (response.isSuccessful) {
                    Result.success(response.body() ?: emptyList())
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun createBranch(request: BranchCreateRequest): Result<BranchDto> =
            try {
                val response = networkService.createBranch(request)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun getBranchDetail(branchId: String): Result<BranchDetailDto> =
            try {
                val response = networkService.getBranchDetail(branchId)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun deleteBranch(branchId: String): Result<Unit> =
            try {
                val response = networkService.deleteBranch(branchId)
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun getInventory(): Result<List<InventoryItemDto>> =
            try {
                val response = networkService.getInventory()
                if (response.isSuccessful) {
                    Result.success(response.body() ?: emptyList())
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun addInventoryItem(request: InventoryItemRequest): Result<InventoryItemDto> =
            try {
                val response = networkService.addInventoryItem(request)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun updateInventoryItem(itemId: String, request: InventoryItemRequest): Result<InventoryItemDto> =
            try {
                val response = networkService.updateInventoryItem(itemId, request)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

        override suspend fun getDashboardStats(): Result<DashboardStatsResponse> =
            try {
                val response = networkService.getDashboardStats()
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Network error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
    }
