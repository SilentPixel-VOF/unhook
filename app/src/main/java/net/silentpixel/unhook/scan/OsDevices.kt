package net.silentpixel.unhook.scan

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A brand a system supports, by the maker's name as Android reports it and as people say it. */
@Serializable
data class OsBrand(
    /** `Build.MANUFACTURER`, or the start of it ("Google", "motorola"); compared ignoring case. */
    val manufacturer: String,
    /** How people name the phones: "Pixel" for Google's. */
    val name: String,
)

@Serializable
data class OsDevice(
    val name: String,
    /** `Build.DEVICE` on the phone: "shiba" for a Pixel 8. */
    val codename: String,
    val manufacturer: String,
    /** The end of security updates for a phone on extended support, as the source says it. */
    val until: String? = null,
)

/** One system's supported phones, copied from its own page on the day [read]. */
@Serializable
data class OsDeviceList(
    val id: String,
    val name: String,
    val url: String,
    val read: String,
    val brands: List<OsBrand>,
    val devices: List<OsDevice>,
)

/** Whether this phone is on a system's list. */
sealed interface PhoneFit {
    val list: OsDeviceList

    /** The phone's codename is on the list, for the same maker. */
    data class Listed(override val list: OsDeviceList, val device: OsDevice) : PhoneFit

    /** The system supports some phones of this maker, but not this codename. */
    data class NotListed(override val list: OsDeviceList, val brand: OsBrand) : PhoneFit

    /** The system supports no phone of this maker at all. */
    data class OtherBrand(override val list: OsDeviceList) : PhoneFit
}

/**
 * The supported-phone lists in `assets/devices.json`, and the rule that places this phone on each.
 * The phone is named by `Build.MANUFACTURER` and `Build.DEVICE`, which need no permission. A list
 * says what a project supports; a phone not on it is "not on the list", which the report never
 * turns into "cannot run it" unless the maker itself is not supported. Pure, so it has tests
 * (OsDevicesTest).
 */
@Serializable
data class OsDevices(val lists: List<OsDeviceList>, val lineageos: String) {

    fun fit(manufacturer: String, device: String): List<PhoneFit> = lists.map { list ->
        val brand = list.brands.firstOrNull { manufacturer.sameMaker(it.manufacturer) }
        val listed =
            list.devices.firstOrNull {
                it.codename.equals(device.trim(), ignoreCase = true) &&
                    manufacturer.sameMaker(it.manufacturer)
            }
        when {
            listed != null -> PhoneFit.Listed(list, listed)
            brand != null -> PhoneFit.NotListed(list, brand)
            else -> PhoneFit.OtherBrand(list)
        }
    }

    companion object {
        const val ASSET = "devices.json"

        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): OsDevices = json.decodeFromString(serializer(), text)

        /** "SHIFT" matches a maker that reports itself as "SHIFT GmbH". */
        private fun String.sameMaker(listed: String): Boolean =
            trim().startsWith(listed, ignoreCase = true)
    }
}

/** This phone as Android names it, and where it falls on each system's list. */
data class ThisPhone(
    /** `Build.MANUFACTURER`, as reported ("motorola", "OPPO"). */
    val manufacturer: String,
    /** `Build.MODEL` ("motorola edge 60 fusion", "CPH1951"). */
    val model: String,
    /** `Build.DEVICE`, the codename the lists use. */
    val device: String,
    val fits: List<PhoneFit>,
    /** LineageOS's device list, linked rather than bundled. */
    val lineageos: String,
) {
    /** The maker as people write it: "Motorola" for "motorola", "OPPO" left alone. */
    val maker: String
        get() = manufacturer.trim().replaceFirstChar { it.uppercase() }

    /** The model with its maker in front, unless the model already starts with it. */
    val name: String
        get() =
            if (model.trim().startsWith(manufacturer.trim(), ignoreCase = true)) {
                maker + model.trim().drop(manufacturer.trim().length)
            } else {
                "$maker ${model.trim()}"
            }

    companion object {
        fun of(manufacturer: String, model: String, device: String, devices: OsDevices) =
            ThisPhone(
                manufacturer,
                model,
                device,
                devices.fit(manufacturer, device),
                devices.lineageos,
            )
    }
}
