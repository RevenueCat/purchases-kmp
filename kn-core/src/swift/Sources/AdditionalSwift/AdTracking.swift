import Foundation
import RevenueCat

/// Bridges `Purchases.shared.adTracker` into `@objc`-visible entry points, since Kotlin/Native cinterop only
/// sees declarations reachable from the generated Objective-C header and the ad tracking API is Swift-only.
@available(iOS 15.0, tvOS 15.0, macOS 12.0, watchOS 8.0, *)
@objc
public class AdTracking: NSObject {

    @objc
    public static func configure(builder: Configuration.Builder, adTrackingEnabled: Bool) {
        _ = builder.with(adTrackingEnabled: adTrackingEnabled)
    }

    @objc
    public static func getEnabled() -> Bool {
        return Purchases.shared.adTracker.isEnabled
    }

    @objc
    public static func setEnabled(_ enabled: Bool) {
        Purchases.shared.adTracker.isEnabled = enabled
    }

    @objc
    public static func trackAdDisplayed(
        networkName: String?,
        mediatorName: String,
        adFormat: String,
        placement: String?,
        adUnitId: String,
        impressionId: String
    ) {
        Purchases.shared.adTracker.trackAdDisplayed(.init(
            networkName: networkName,
            mediatorName: MediatorName(rawValue: mediatorName),
            adFormat: AdFormat(rawValue: adFormat),
            placement: placement,
            adUnitId: adUnitId,
            impressionId: impressionId
        ))
    }

    @objc
    public static func trackAdOpened(
        networkName: String?,
        mediatorName: String,
        adFormat: String,
        placement: String?,
        adUnitId: String,
        impressionId: String
    ) {
        Purchases.shared.adTracker.trackAdOpened(.init(
            networkName: networkName,
            mediatorName: MediatorName(rawValue: mediatorName),
            adFormat: AdFormat(rawValue: adFormat),
            placement: placement,
            adUnitId: adUnitId,
            impressionId: impressionId
        ))
    }

    @objc
    public static func trackAdLoaded(
        networkName: String?,
        mediatorName: String,
        adFormat: String,
        placement: String?,
        adUnitId: String,
        impressionId: String
    ) {
        Purchases.shared.adTracker.trackAdLoaded(.init(
            networkName: networkName,
            mediatorName: MediatorName(rawValue: mediatorName),
            adFormat: AdFormat(rawValue: adFormat),
            placement: placement,
            adUnitId: adUnitId,
            impressionId: impressionId
        ))
    }

    @objc
    public static func trackAdRevenue(
        networkName: String?,
        mediatorName: String,
        adFormat: String,
        placement: String?,
        adUnitId: String,
        impressionId: String,
        revenueMicros: Int64,
        currency: String,
        precision: String
    ) {
        Purchases.shared.adTracker.trackAdRevenue(.init(
            networkName: networkName,
            mediatorName: MediatorName(rawValue: mediatorName),
            adFormat: AdFormat(rawValue: adFormat),
            placement: placement,
            adUnitId: adUnitId,
            impressionId: impressionId,
            revenueMicros: Int(clamping: revenueMicros),
            currency: currency,
            precision: AdRevenue.Precision(rawValue: precision)
        ))
    }

    @objc
    public static func trackAdFailedToLoad(
        mediatorName: String,
        adFormat: String,
        placement: String?,
        adUnitId: String,
        mediatorErrorCode: NSNumber?
    ) {
        Purchases.shared.adTracker.trackAdFailedToLoad(.init(
            mediatorName: MediatorName(rawValue: mediatorName),
            adFormat: AdFormat(rawValue: adFormat),
            placement: placement,
            adUnitId: adUnitId,
            mediatorErrorCode: mediatorErrorCode?.intValue
        ))
    }

    @objc
    public static func trackAdRewardEarnedUnverified(
        networkName: String?,
        mediatorName: String,
        adFormat: String,
        placement: String?,
        adUnitId: String,
        impressionId: String
    ) {
        Purchases.shared.adTracker.trackAdRewardEarnedUnverified(.init(
            networkName: networkName,
            mediatorName: MediatorName(rawValue: mediatorName),
            adFormat: AdFormat(rawValue: adFormat),
            placement: placement,
            adUnitId: adUnitId,
            impressionId: impressionId
        ))
    }

    @objc
    public static func trackRewardedAdPromptShown(
        mediatorName: String,
        placement: String?,
        adUnitId: String
    ) {
        Purchases.shared.adTracker.trackRewardedAdPromptShown(.init(
            mediatorName: MediatorName(rawValue: mediatorName),
            placement: placement,
            adUnitId: adUnitId
        ))
    }

    @objc
    public static func trackRewardedAdPromptAccepted(
        mediatorName: String,
        placement: String?,
        adUnitId: String
    ) {
        Purchases.shared.adTracker.trackRewardedAdPromptAccepted(.init(
            mediatorName: MediatorName(rawValue: mediatorName),
            placement: placement,
            adUnitId: adUnitId
        ))
    }
}
