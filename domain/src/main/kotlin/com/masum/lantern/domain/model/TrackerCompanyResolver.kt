package com.masum.lantern.domain.model

object TrackerCompanyResolver {

    private val domainToCompany: Map<String, String> = hashMapOf(
        "app-measurement.com" to "Google Analytics",
        "google-analytics.com" to "Google Analytics",
        "googletagmanager.com" to "Google Tag Manager",
        "doubleclick.net" to "Google Ads",
        "googlesyndication.com" to "Google Ads",
        "googleadservices.com" to "Google Ads",
        "admob.com" to "Google AdMob",
        "crashlytics.com" to "Firebase Crashlytics",
        "firebaselogging-pa.googleapis.com" to "Firebase",
        "graph.facebook.com" to "Meta / Facebook",
        "facebook.com" to "Meta / Facebook",
        "fbcdn.net" to "Meta / Facebook",
        "instagram.com" to "Meta / Instagram",
        "appsflyer.com" to "AppsFlyer",
        "appsflyersdk.com" to "AppsFlyer",
        "adjust.com" to "Adjust",
        "adjust.io" to "Adjust",
        "branch.io" to "Branch",
        "app.link" to "Branch",
        "mixpanel.com" to "Mixpanel",
        "amplitude.com" to "Amplitude",
        "sentry.io" to "Sentry",
        "byteoversea.com" to "ByteDance / TikTok",
        "tiktokv.com" to "ByteDance / TikTok",
        "ibytedtos.com" to "ByteDance / TikTok",
        "unityads.unity3d.com" to "Unity Ads",
        "applovin.com" to "AppLovin",
        "applvn.com" to "AppLovin",
        "ironsrc.com" to "ironSource",
        "supersonicads.com" to "ironSource",
        "vungle.com" to "Vungle",
        "chartboost.com" to "Chartboost",
        "inmobi.com" to "InMobi",
        "mopub.com" to "MoPub",
        "taboola.com" to "Taboola",
        "outbrain.com" to "Outbrain",
        "criteo.com" to "Criteo",
        "scorecardresearch.com" to "Comscore",
        "amazon-adsystem.com" to "Amazon Ads",
        "clarity.ms" to "Microsoft Clarity",
        "appcenter.ms" to "Microsoft App Center",
        "flurry.com" to "Yahoo / Flurry",
        "onesignal.com" to "OneSignal",
        "braze.com" to "Braze",
        "clevertap.com" to "CleverTap",
        "moengage.com" to "MoEngage",
        "bugsnag.com" to "Bugsnag",
        "datadoghq.com" to "Datadog",
        "segment.io" to "Segment",
        "segment.com" to "Segment",
        "hubspot.com" to "HubSpot",
        "ads-twitter.com" to "X / Twitter Ads",
        "sc-static.net" to "Snap Ads",
        "appmetrica.yandex.net" to "Yandex AppMetrica",
        "umeng.com" to "Umeng",
        "miui.com" to "Xiaomi Telemetry",
        "hicloud.com" to "Huawei Telemetry"
    )

    fun resolve(domain: String): String? {
        var current = domain.trim().lowercase().trimEnd('.')
        while (current.isNotEmpty()) {
            domainToCompany[current]?.let { return it }
            val dotIndex = current.indexOf('.')
            if (dotIndex == -1) break
            current = current.substring(dotIndex + 1)
        }
        return null
    }
}
