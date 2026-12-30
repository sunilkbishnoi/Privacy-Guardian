# Privacy Guardian

Android privacy monitoring and permission audit source files. This checkout is a collection of Kotlin sources and design notes. It does not contain a complete buildable Android Studio project.

## Source map

- Authentication: [LoginFragment](LoginFragment.kt), [RegisterFragment](RegisterFragment.kt), [ForgotPasswordFragment](ForgotPasswordFragment.kt), [AuthViewModel](AuthViewModel.kt), [FirebaseAuthRepository](FirebaseAuthRepository.kt) and [User](User.kt).
- Monitoring: [MonitoringService](MonitoringService.kt) and [DetectionStrategy](DetectionStrategy.kt).
- Storage: [AppDatabase](AppDatabase.kt) and [AccessEventDao](AccessEventDao.kt).
- UI: [DashboardFragment](DashboardFragment.kt), [LogsFragment](LogsFragment.kt) and [SettingsFragment](SettingsFragment.kt).

Review [architecture](app_architecture.md), [dependencies](build.gradle) and the [release checklist](release_checklist.md) before integration. A host Android project must supply the manifest, resources, build configuration and its own Firebase setup.
