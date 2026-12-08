package org.bytefred.rotsysview.ui

import kotlinx.browser.window

/** `location.search`; a change replaces the address (`history.replaceState`): no reload, no history entry. */
private object BrowserAddressBar : AddressBar {
    override var search: String
        get() = window.location.search
        set(value) {
            val location = window.location
            if (value != location.search) window.history.replaceState(null, "", location.pathname + value + location.hash)
        }
}

actual val platformAddressBar: AddressBar? = BrowserAddressBar
