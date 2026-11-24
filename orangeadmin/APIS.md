# API Documentation & Network Endpoints

This document catalogs all network endpoints used across the application screens and ViewModels, detailing the request payloads, expected responses, and implementation status in the `ntwk` and `repository` layers.

---

## Summary of Screens & Network Requests

| Screen / Component | ViewModel / Handler | HTTP Method | Endpoint | Description |
| :--- | :--- | :--- | :--- | :--- |
| [LoginScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/onboarding/LoginScreen.kt) | `AuthViewModel` | `POST` | `/api/login` | Authenticates user credentials |
| [ConfirmInformationScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/onboarding/ConfirmInformationScreen.kt) | `AuthViewModel` | `POST` | `/api/register` | Registers a new admin account with company details and logo upload |
| [HomeScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/HomeScreen.kt) & Startup | `MainViewModel` | `GET` | `/api/user` | Fetches authenticated user profile data |
| [SettingsScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/SettingsScreen.kt) / Account | `AuthViewModel` | `PUT` | `/api/user` | Updates user profile details and avatar image |
| [SettingsAccountScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/SettingsAccountScreen.kt) | `AuthViewModel` | `POST` | `/api/logout` | Logs out the current user session |
| [SettingsAccountScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/SettingsAccountScreen.kt) | `AuthViewModel` | `DELETE` | `/api/user` | Deletes the authenticated user account |
| Background Interceptor | `AuthAuthenticator` | `POST` | `/api/refresh-token` | Refreshes expired access tokens using a refresh token |
| [BranchesScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/BranchesScreen.kt) | Branch Management | `GET` | `/api/branches` | Fetches list of all store branches |
| [BranchLocationScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/BranchLocationScreen.kt) | Branch Management | `POST` | `/api/branches` | Creates a new store branch |
| [BranchDetailScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/BranchDetailScreen.kt) | Branch Management | `GET` | `/api/branches/{id}` | Fetches branch details and stats |
| Branch Management | Branch Management | `DELETE` | `/api/branches/{id}` | Deletes or deactivates a branch |
| Inventory / Branch Inventory | Inventory Management | `GET` | `/api/inventory` | Fetches store/branch inventory items |
| [AddInventoryItemScreen.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/AddInventoryItemScreen.kt) | Inventory Management | `POST` | `/api/inventory` | Adds a new inventory item |
| Inventory Management | Inventory Management | `PUT` | `/api/inventory/{id}` | Updates an inventory item |
| [PopulatedDashboard.kt](file:///home/shrmrm/y4p/orangeadmin/app/src/main/java/com/sixteenhalves/orangeadmin/screens/main/PopulatedDashboard.kt) | Dashboard | `GET` | `/api/dashboard/stats` | Fetches aggregated dashboard sales and metrics |

---

## Detailed Endpoint Specifications

### 1. Login User
- **Endpoint:** `POST /api/login`
- **Data Sent (Request Body):** `AuthLoginFlowData` (JSON)
- **Data Expected Back:** `AuthResponse` (`token`, `refreshToken`, `user`)
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 2. Register Account
- **Endpoint:** `POST /api/register`
- **Data Sent (Multipart Form Data):** `email`, `name`, `password`, `company_name`, `company_desc`, `logo`
- **Data Expected Back:** `User?`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 3. Get Current User Profile
- **Endpoint:** `GET /api/user`
- **Data Sent:** None (Bearer Token in Header)
- **Data Expected Back:** `User?`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 4. Update User Profile & Avatar
- **Endpoint:** `PUT /api/user`
- **Data Sent (Multipart Form Data):** `name`, `email`, `avatar` (File Part)
- **Data Expected Back:** `User?`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 5. Refresh Token
- **Endpoint:** `POST /api/refresh-token`
- **Data Sent (Request Body):** `RefreshRequest` (`refreshToken`)
- **Data Expected Back:** `AuthResponse`
- **Implementation Status:** Implemented in `NetworkService`.

---

### 6. Logout User
- **Endpoint:** `POST /api/logout`
- **Data Sent:** None (Bearer Token in Header)
- **Data Expected Back:** `User?`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 7. Delete Account
- **Endpoint:** `DELETE /api/user`
- **Data Sent:** None (Bearer Token in Header)
- **Data Expected Back:** `Unit`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 8. Get Branches
- **Endpoint:** `GET /api/branches`
- **Data Sent:** None (Bearer Token in Header)
- **Data Expected Back:** `List<BranchDto>`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 9. Create Branch
- **Endpoint:** `POST /api/branches`
- **Data Sent (Request Body):** `BranchCreateRequest` (`name`, `code`, `location`, `county`, `constituency`, `ward`)
- **Data Expected Back:** `BranchDto`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 10. Get Branch Detail
- **Endpoint:** `GET /api/branches/{id}`
- **Data Sent:** Path parameter `id`
- **Data Expected Back:** `BranchDetailDto` (includes `BranchStatsDto`)
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 11. Delete Branch
- **Endpoint:** `DELETE /api/branches/{id}`
- **Data Sent:** Path parameter `id`
- **Data Expected Back:** `Unit`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 12. Get Inventory
- **Endpoint:** `GET /api/inventory`
- **Data Sent:** None (Bearer Token in Header)
- **Data Expected Back:** `List<InventoryItemDto>`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 13. Add Inventory Item
- **Endpoint:** `POST /api/inventory`
- **Data Sent (Request Body):** `InventoryItemRequest` (`branch_id`, `name`, `category_id`, `stock_quantity`, `price_cents`)
- **Data Expected Back:** `InventoryItemDto`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 14. Update Inventory Item
- **Endpoint:** `PUT /api/inventory/{id}`
- **Data Sent:** Path parameter `id`, Body: `InventoryItemRequest`
- **Data Expected Back:** `InventoryItemDto`
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.

---

### 15. Get Dashboard Stats
- **Endpoint:** `GET /api/dashboard/stats`
- **Data Sent:** None (Bearer Token in Header)
- **Data Expected Back:** `DashboardStatsResponse` (`total_sales_cents`, `ordersCount`, `active_branches_count`)
- **Implementation Status:** Implemented in `NetworkService` & `UserRepository`.
