# Remote, apps and screensavers

[Русский](FAQ.md) · [Overview](../README-EN.md) · [Install and restore](INSTALL-EN.md) · [Privacy](#privacy)

**Why does the Home button bring up my usual launcher?** Google can retain priority on some devices. Android may ask you to choose a home screen again after installation. To try PanoramaTV, keep your current launcher and [open PanoramaTV from Apps](INSTALL-EN.md).

**How do I leave PanoramaTV?** If you opened it from Apps and another launcher is the default, return to the first row and press Back. When PanoramaTV is the default launcher, pressing Back on that row keeps it open.

**How do I change the language or assign a button?** From the first row, press **Up**, then **OK**. Choose **Language** or **Remote buttons** in Control Center. Try a color key when mapping a button. Some keys are reserved by the firmware. **Netflix** has its own menu entry. Build 2 adds a dedicated **Prime Video** entry on Mi Box 4 running Android TV 9 with PI.3933. It is off by default. [Setup, screenshots and undo](REMOTE-EN.md).

**How do I change a tile?** Hold **OK**. Choose a background, icon or position. To bring an app to the top row, select **Add to favorites** on a lower tile and choose the tile to replace. New apps appear at the end of the list.

![Choosing a landscape for VLC](media/lagoon-en.jpg)

**Can I uninstall an app?** Hold **OK** and choose **Uninstall app**. Cancel is selected first. Confirming the uninstall in Android erases the app’s local data. This option is hidden for system apps and launchers.

**What does Recent apps show?** Up to 12 distinct apps opened through PanoramaTV. Opening an app again moves it to the top. Some may already be closed. If available, confirm a force stop in Android’s App info screen.

**How do I set a screensaver?** In Control Center, open **Screensaver → Screensaver gallery**. Select a tile and press **OK**. Play a sample or choose **Set as default** to keep it. Adjust the timer under **Screensaver → Start after**. By default, Places starts after three minutes of inactivity inside Panorama.

![Places showing Kuang Si Falls in Laos](media/places-en.jpg)

## Privacy

Only the [Prime Video shortcut](REMOTE-EN.md#prime) needs `READ_LOGS` via ADB. It lets the entire app read system logs, including entries from other apps. The handler looks for the button event without saving or sending logs. Turning off or resetting the shortcut and ending a temporary session all leave this permission in place. Revoke it separately via ADB.

Your layout, preferences and launch history stay on the device. Others using the same profile can see the history. If you assign Recent apps to the [Netflix button](REMOTE-EN.md#netflix), another app can also display your history by opening the Netflix link. App data backup is disabled.

Places includes 14 offline photos. **Online photos** are off by default. When you enable them, PanoramaTV requests descriptions from Wikipedia and images from Wikimedia Commons over HTTPS. These services see your IP address and requests for articles and files. The `User-Agent` header identifies PanoramaTV, its version and the Android TV platform. Requests exclude your app list and launch history. Press **Up** on a downloaded photo to see the author, license and source.

Updates can run in the background about once a day. Both languages share a cache of up to 24 photos and 48 MiB. To stop downloads, choose **Places → Online photos → Off**. If hidden, switch from Single photo to a slideshow. Changing screensavers alone leaves downloads enabled. To remove cached files, use **Clear cache** in Android’s App info screen.

[Image credits](MEDIA.md) · [Security](../SECURITY-EN.md)
