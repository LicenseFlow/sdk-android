# Changelog — LicenseFlow Android (Kotlin) SDK

All notable changes to the Android SDK.
This project follows [Semantic Versioning](https://semver.org/).

Maven coordinates: `dev.licenseflow:licenseflow-android`

## [2.4.0](https://github.com/Lade007/seamless-ux-studio/compare/sdk-android-vv2.3.0...sdk-android-vv2.4.0) (2026-12-08)


### Features

* implement edge micro-caching and api proxy worker for licenseflow ([9c85bb4](https://github.com/Lade007/seamless-ux-studio/commit/9c85bb465441bf57a40cc4745fac1f46cf489262))
* **platform:** consolidate duplicate pages, modernize sidebar, enforce tier gating, and align CLI/SDK canonical endpoints ([e2d2d68](https://github.com/Lade007/seamless-ux-studio/commit/e2d2d68404960b9e555cb8af56379cba28ae5bb9))

## [2.4.0](https://github.com/Lade007/seamless-ux-studio/compare/sdk-android-vv2.3.0...sdk-android-vv2.4.0) (2026-12-08)


### Features

* implement edge micro-caching and api proxy worker for licenseflow ([9c85bb4](https://github.com/Lade007/seamless-ux-studio/commit/9c85bb465441bf57a40cc4745fac1f46cf489262))
* **platform:** consolidate duplicate pages, modernize sidebar, enforce tier gating, and align CLI/SDK canonical endpoints ([e2d2d68](https://github.com/Lade007/seamless-ux-studio/commit/e2d2d68404960b9e555cb8af56379cba28ae5bb9))

## [2.3.0] - 2026-10-13

### Changed
- Core calls (verify, activate, deactivate, checkout, lease status, offline, usage, entitlements, authorize) use the new canonical API addresses on api.licenseflow.dev, e.g. `/v1/licenses/verify`.
- If the gateway does not recognise a new address it falls back once to the legacy path. Self-hosted and direct backend URLs keep using legacy paths.
- Legacy paths remain supported indefinitely; no code changes are required.

## [2.2.0] - 2026-09-03

### Features
- **Identity-based entitlement resolution** — resolve the effective entitlement
  set for a signed-in user without prompting for a license key.
- **Seat leases** — floating-seat checkout/checkin with automatic renewal and
  hardware-bound fingerprints (`ANDROID_ID` + app signature).
- **Offline entitlement cache** — `EntitlementCache` with TTL,
  `CacheFirst` / `StaleWhileRevalidate` / `NetworkFirst` strategies and a
  configurable offline grace period (default 72h).
- **`LicenseFlowSdk.VERSION` / `USER_AGENT`** exposed for diagnostics.

### Build
- Publishable to Maven Central via the Sonatype Central Portal with GPG-signed
  artifacts, sources and Javadoc jars, and full POM metadata.
- Gradle settings, wrapper configuration and a JVM unit-test source set added.

### Documentation
- README coordinates corrected to `dev.licenseflow:licenseflow-android:2.2.0`.

## [2.1.0] - 2026-08-06

### Features
- Initial Kotlin SDK: hardware-bound activation, license verification, lease
  management, EncryptedSharedPreferences lease caching, update checks.
