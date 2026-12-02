# Sample app configuration

Set these values in the repository root's gitignored `local.properties` file:

```properties
revenuecat.apiKey.google=YOUR_GOOGLE_PUBLIC_SDK_KEY
revenuecat.apiKey.apple=YOUR_APPLE_PUBLIC_SDK_KEY
revenuecat.appUserId=YOUR_TEST_USER_ID

# Optional overrides for the Reward Verification Testing screen.
admob.rewardedAdUnitId.google=YOUR_ANDROID_REWARDED_AD_UNIT_ID
admob.rewardedAdUnitId.apple=YOUR_IOS_REWARDED_AD_UNIT_ID
```

Rebuild the app after changing these values. Ad-unit overrides default to Google's
test rewarded-ad IDs when absent or blank. Use regular rewarded units, matching
the platform and the app's AdMob application ID. The expected-rewards lookup and
ad loader use the same configured unit.
