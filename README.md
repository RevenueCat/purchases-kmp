# purchases-kmp

The RevenueCat SDK for Kotlin Multiplatform. It wraps RevenueCat's Android and iOS SDKs and handles purchases, entitlements, and subscription status.

[![Maven Central](https://img.shields.io/maven-central/v/com.revenuecat.purchases/purchases-kmp-core)](https://central.sonatype.com/artifact/com.revenuecat.purchases/purchases-kmp-core) [![License: MIT](https://img.shields.io/github/license/RevenueCat/purchases-kmp)](https://github.com/RevenueCat/purchases-kmp/blob/main/LICENSE)

[Docs](https://www.revenuecat.com/docs?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp) · [Install guide](https://www.revenuecat.com/docs/getting-started/installation/kotlin-multiplatform?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp) · [Changelog](https://github.com/RevenueCat/purchases-kmp/releases) · [Migration guide](https://github.com/RevenueCat/purchases-kmp/blob/main/migrations/4.0.0-MIGRATION.md)

## Requirements

| Requirement | Minimum |
|---|---|
| Kotlin | 2.3.20 |
| Java | 8 |
| Android | 6.0 (API level 23) |
| Android compile SDK | API 35 (API 36 with `purchases-kmp-either`) |
| iOS | 13.0 |
| watchOS | 7.0 |

`purchases-kmp-ui` (Paywalls and Customer Center) needs Android 7.0 (API level 24) and iOS 15.0 or later, and isn't available on watchOS.

## Installation

Add the SDK from Maven Central with Gradle. In `libs.versions.toml`:

```toml
[versions]
purchases-kmp = "<latest version>"

[libraries]
purchases-core = { module = "com.revenuecat.purchases:purchases-kmp-core", version.ref = "purchases-kmp" }
```

Then add the dependency to `commonMain` in your module's `build.gradle.kts`:

```kotlin
kotlin {
    // ...
    sourceSets {
        // ...
        commonMain.dependencies {
            implementation(libs.purchases.core)
        }
    }
}
```

The SDK calls native iOS code through generated Kotlin bindings, so opt in to `ExperimentalForeignApi` in your iOS source sets:

```kotlin
kotlin {
    // ...
    sourceSets {
        // ...
        named { it.lowercase().startsWith("ios") }.configureEach {
            languageSettings {
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
            }
        }
    }
}
```

The native iOS SDK is compiled into the library, so iOS needs no CocoaPods or Swift Package Manager dependency. Other setup:

- iOS: some projects only compile with `isStatic = true` in the iOS targets' `binaries.framework` block. See [Build static binaries for iOS targets](https://www.revenuecat.com/docs/getting-started/installation/kotlin-multiplatform?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp#build-static-binaries-for-ios-targets).
- Android: set your Activity's `launchMode` to `standard` or `singleTop`. Other modes can cancel a purchase when the user leaves your app to verify it. See [Set the correct launchMode](https://www.revenuecat.com/docs/getting-started/installation/kotlin-multiplatform?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp#set-the-correct-launchmode-for-android).
- Amazon Appstore: add Android's `purchases-store-amazon` module to `androidMain`. Use the version of the Android `purchases` library that `purchases-kmp-core` depends on (Gradle's `dependencies` task shows it on your Android runtime classpath), not the `purchases-kmp` version. For Amazon builds, configure with your Amazon app's public API key and set `store = Store.AMAZON`. See the [version 3 migration guide](https://github.com/RevenueCat/purchases-kmp/blob/main/migrations/3.0.0-MIGRATION.md#explicitly-add-amazon-module-if-needed).

The SDK's own artifacts share the group `com.revenuecat.purchases` and the `purchases-kmp` version:

| Package | What it's for | When you need it |
|---|---|---|
| `purchases-kmp-core` | Purchases, entitlements, subscription status | Always |
| `purchases-kmp-ui` | Paywalls and Customer Center, on Android and iOS | You show RevenueCat Paywalls or Customer Center. See the [Paywalls install steps](https://www.revenuecat.com/docs/tools/paywalls/installation?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp#kotlin-multiplatform-installation) |
| `purchases-kmp-either` | Suspend functions that return Arrow's `Either` | You handle errors with Arrow. Raises the compile SDK floor to API 36 |
| `purchases-kmp-result` | Suspend functions that return `kotlin.Result` | You handle errors with `kotlin.Result` |

## Quick start

Before you start, create a RevenueCat project, connect your store or start with the Test Store, and add an entitlement. See the [Quickstart](https://www.revenuecat.com/docs/getting-started/quickstart?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp).

Configure the SDK once, early in your app's lifecycle. Pass the public API key for the current platform (for example through `expect`/`actual`), or the Test Store key while you test. Omit `appUserId` to have RevenueCat generate an anonymous ID.

```kotlin
import com.revenuecat.purchases.kmp.LogLevel
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.configure

Purchases.logLevel = LogLevel.DEBUG
Purchases.configure(apiKey = "<google_or_apple_api_key>") {
    appUserId = "<app_user_id>"
}
```

Check whether the user has an active entitlement before you show a paywall:

```kotlin
Purchases.sharedInstance.getCustomerInfo(
  onError = { error -> /* Optional error handling */ },
  onSuccess = { customerInfo ->
    if (customerInfo.entitlements[<my_entitlement_identifier>]?.isActive == true) {
      // Grant user "pro" access
    }
  }
)
```

## What's included

- [Paywalls](https://www.revenuecat.com/docs/tools/paywalls?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): build single-screen or multi-step paywalls in the dashboard, change them without an app update, and show them with the `Paywall` composable on Android and iOS.
- [Customer Center](https://www.revenuecat.com/docs/tools/customer-center?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): a self-service screen where users manage their subscriptions and restore purchases, on Android and iOS.
- [Placements](https://www.revenuecat.com/docs/tools/targeting/placements?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): serve a different Offering at each paywall location in your app.
- [Test Store](https://www.revenuecat.com/docs/test-and-launch/sandbox/test-store?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): test purchases before you set up App Store Connect or Google Play Console.
- [In-app currency](https://www.revenuecat.com/docs/offerings/in-app-currency?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): read the current Customer's in-app currency balances.
- [Redemption Links](https://www.revenuecat.com/docs/web/redemption-links?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): unlock a web purchase in your app from a deep link.
- [iOS subscription offers](https://www.revenuecat.com/docs/subscription-guidance/subscription-offers/ios-subscription-offers?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): promotional offers, the offer code redemption sheet, and win-back offers.
- [Your own purchase code](https://www.revenuecat.com/docs/migrating-to-revenuecat/sdk-or-not/finishing-transactions?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): set `purchasesAreCompletedBy` when your app completes purchases itself.
- [Trusted Entitlements](https://www.revenuecat.com/docs/customers/trusted-entitlements?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): the SDK checks a signature on entitlement data so your app can detect tampered responses. It runs in informational mode by default: it reports the result and doesn't block access.
- [Ad Monetization](https://www.revenuecat.com/docs/ad-monetization/manual-integration?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): report ad impressions, clicks, and revenue next to subscription data. Kotlin Multiplatform has no AdMob adapter, so you send ad events through `adTracker`. On Apple platforms, ad tracking needs iOS 15 or watchOS 8 or later.

## Documentation

- [Install guide](https://www.revenuecat.com/docs/getting-started/installation/kotlin-multiplatform?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): Gradle setup, iOS build settings, Android `launchMode`, and the AndroidX App Startup requirement.
- [Configure the SDK](https://www.revenuecat.com/docs/getting-started/configuring-sdk?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): API keys, debug logs, Test Store, and other configuration options.
- [Displaying paywalls](https://www.revenuecat.com/docs/tools/paywalls/displaying-paywalls?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): present a paywall from Compose Multiplatform with the `Paywall` composable.
- [Testing purchases](https://www.revenuecat.com/docs/test-and-launch/sandbox?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): Test Store and sandbox testing.
- [Migration guide](https://github.com/RevenueCat/purchases-kmp/blob/main/migrations/4.0.0-MIGRATION.md): changes in the current major version, including the Android compile SDK floor and Arrow 2 in `purchases-kmp-either`.
- [KobanKat migration guide](https://github.com/RevenueCat/purchases-kmp/blob/main/migrations/KobanKat-MIGRATION.md): new Maven coordinates and package names for apps moving from KobanKat, the independent project this SDK started as.
- [Kotlin Multiplatform codelab](https://revenuecat.github.io/codelabs/kmp.html): a step-by-step tutorial covering installation, purchases, entitlement checks, and a paywall screen.

## Using an AI coding agent

Your agent's training data is likely older than the current version of this SDK. Point it at current sources:

- [llms.txt](https://www.revenuecat.com/docs/llms.txt?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): an index of the docs. Add `.md` to any docs URL for a Markdown version.
- [RevenueCat MCP server](https://www.revenuecat.com/docs/tools/mcp?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp): lets your agent read and change your RevenueCat project configuration.
- [AI Toolkit](https://github.com/RevenueCat/ai-toolkit): installs RevenueCat skills and the MCP server in one step.
- [Releases](https://github.com/RevenueCat/purchases-kmp/releases): check the latest version before adding the dependency.

## Getting help

- Bugs: open an issue in [this repo](https://github.com/RevenueCat/purchases-kmp/issues).
- Account or configuration questions: [RevenueCat Support](https://www.revenuecat.com/docs/revenuecat-support/support-first-steps?utm_source=github&utm_medium=sdk_readme&utm_content=purchases-kmp).
- Discussion: [RevenueCat Community](https://community.revenuecat.com/).

## Contributing

This repository is published from the `main` branch and release tags of RevenueCat's internal development repository. Issues are tracked here. Pull requests are welcome: a maintainer reviews them here and brings accepted changes into the internal repository, so they can't be merged directly.

## License

MIT. See [LICENSE](https://github.com/RevenueCat/purchases-kmp/blob/main/LICENSE).
