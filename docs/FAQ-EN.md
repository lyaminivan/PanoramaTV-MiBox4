# Remote, apps and screensavers

[Русский](FAQ.md) · [Overview](../README-EN.md) · [Install and restore](INSTALL-EN.md) · [Privacy](#privacy)

**Where should I start?** [Five steps from download to Home](INSTALL-EN.md) cover connecting to an agent, choosing services, trying the app and checking Home. [Use a USB drive instead](INSTALL-EN.md#manual) if you just want to try it.

**Why does Home still open Google?** First [check your launcher selection](INSTALL-EN.md#home). On PI.3933 the stock launcher can retain priority. If Google still opens, leave it enabled. Open PanoramaTV from Apps. [How to restore your previous screen](INSTALL-EN.md#restore).

**Do I need to turn off all five services?** No. You can leave them all enabled. The [63% reduction](RESULTS-EN.md#performance) was in launcher memory use. We did not see a lasting increase in available system memory from disabling the five services.

**How do I leave PanoramaTV?** If you opened it from Apps and another launcher is the default, return to the first row and press Back. When PanoramaTV is the default launcher, pressing Back on that row keeps it open.

**Where are PanoramaTV settings?** Press <kbd>Up</kbd> on the first row. The gear **⚙️** next to Wi-Fi in the top right will light up. Press <kbd>OK</kbd>. In Control Center, choose **Language** or **Remote buttons**. [See the screenshots](REMOTE-EN.md#menu).

**How do I remap Netflix?** In Remote buttons, select **Netflix**, choose an app and select **Save**. You only need the remote. [Test or undo the change](REMOTE-EN.md#netflix).

**Why is Prime Video missing?** This entry appears in build 2 on Mi Box 4 with Android TV 9 and firmware PI.3933. If it is missing, leave permissions alone. Try [a spare color button](REMOTE-EN.md#spare).

**I picked YouTube but see “Shortcut disabled”. What next?** Your choice is saved. If you see “READ_LOGS required”, you need a computer. [Follow five steps with an agent](AGENT-EN.md#prime-agent). If you see **Turn on**, [select a mode with your remote](REMOTE-EN.md#prime-enable).

**My computer and Mi Box are on the same Wi-Fi, but the agent cannot find the box.** Check whether the box allows a connection and look for a prompt on the TV. [Connection guide](AGENT-EN.md#connect).

**Why did the button stop working after a reboot?** This is expected in Until reboot mode. If the assignment and permission are still in place, select **Turn on** again and choose **Enable autostart**. [Test the result](REMOTE-EN.md#prime-test).

**How do I change a tile?** Hold **OK**. Choose a background, icon or position. To bring an app to the top row, select **Add to favorites** on a lower tile and choose the tile to replace. New apps appear at the end of the list.

![Choosing a landscape for VLC](media/lagoon-en.jpg)

**Can I uninstall an app?** Hold **OK** and choose **Uninstall app**. Cancel is selected first. Confirming the uninstall in Android erases the app’s local data. This option is hidden for system apps and launchers.

**What does Recent apps show?** Up to 12 distinct apps opened through PanoramaTV. Opening an app again moves it to the top. Some may already be closed. If available, confirm a force stop in Android’s App info screen.

<a name="saver"></a>

**How do I set a screensaver?** In Control Center, open **Screensaver → Screensaver gallery**. Select a tile and press **OK**. Play a sample or choose **Set as default** to keep it. Adjust the timer under **Screensaver → Start after**. By default, Places starts after three minutes of inactivity inside Panorama.

![Places showing Kuang Si Falls in Laos](media/places-en.jpg)

## Privacy

Only the [Prime Video shortcut](REMOTE-EN.md#prime) needs `READ_LOGS` via ADB. It lets the entire app read system logs, including entries from other apps. The handler looks for the button event without saving or sending logs. Turning off or resetting the shortcut and ending a temporary session all leave this permission in place. Revoke it separately via ADB.

Your layout, preferences and launch history stay on the device. Others using the same profile can see the history. If you assign Recent apps to the [Netflix button](REMOTE-EN.md#netflix), another app can also display your history by opening the Netflix link. App data backup is disabled.

Places includes 14 offline photos. **Online photos** are off by default. When you enable them, PanoramaTV requests descriptions from Wikipedia and images from Wikimedia Commons over HTTPS. These services see your IP address and requests for articles and files. The `User-Agent` header identifies PanoramaTV, its version and the Android TV platform. Requests exclude your app list and launch history. Press **Up** on a downloaded photo to see the author, license and source.

Updates can run in the background about once a day. Both languages share a cache of up to 24 photos and 48 MiB. To stop downloads, choose **Places → Online photos → Off**. If hidden, switch from Single photo to a slideshow. Changing screensavers alone leaves downloads enabled. To remove cached files, use **Clear cache** in Android’s App info screen.

[Image credits](MEDIA.md) · [Security](../SECURITY-EN.md)
