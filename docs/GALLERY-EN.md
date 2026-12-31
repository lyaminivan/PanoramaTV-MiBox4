# How I set up my Xiaomi Mi Box S (MIBOX4, MDZ-22-AB)

[Overview](../README-EN.md) · [Русский](GALLERY.md) · [Start from scratch](INSTALL-EN.md) · [Before and after](RESULTS-EN.md)

When I turn on the TV, I usually know what I want to open. My Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) used to show rows of recommendations underneath my apps. I kept six tiles in view and put everything else one press away. Now I can see the lake behind them.

[Home](#home) · [Tiles](#tiles) · [Control Center](#center) · [Remote](#remote) · [Prime Video](#prime) · [Screensavers](#savers) · [Device captures](#device)

**How to use this gallery.** Select any image for a closer look. I used sample tiles for the menus. You’ll see your own apps after installation. The last four images are screensavers captured directly on my Mi Box.

<a name="home"></a>

## One step to the right and it’s autumn

My favorite part is moving between apps. In this example I start on VLC. One press of <kbd>Right</kbd> takes me to mpv and an autumn forest. I press <kbd>OK</kbd> to launch it.

| VLC · mountain lake | mpv · autumn forest |
|---|---|
| [![VLC · mountain lake](media/home-en.jpg)](media/home-en.jpg) | [![mpv · autumn forest](media/music-en.jpg)](media/music-en.jpg) |

I press <kbd>Down</kbd> for the rest of my apps. To edit a tile in a lower row, I hold <kbd>OK</kbd> on it.

| All apps | Editing Photos in the second row |
|---|---|
| [![All apps](media/grid-en.jpg)](media/grid-en.jpg) | [![Editing Photos in the second row](gallery/lower-en.jpg)](gallery/lower-en.jpg) |

<a name="tiles"></a>

## How I arrange my first row

I can pick a different landscape for each app. I hold <kbd>OK</kbd> on VLC, choose the background option and browse the photos. To bring back the lake, I select the default.

| Edit tile | Choosing a background for VLC |
|---|---|
| [![Edit tile](media/edit-en.jpg)](media/edit-en.jpg) | [![Choosing a background for VLC](media/lagoon-en.jpg)](media/lagoon-en.jpg) |

| Banner, icon or first letter | Choosing a tile to swap with |
|---|---|
| [![Banner, icon or first letter](gallery/icon-en.jpg)](gallery/icon-en.jpg) | [![Choosing a tile to swap with](gallery/swap-en.jpg)](gallery/swap-en.jpg) |

I can start from either row. From Favorites I choose a replacement below. If I’m already on Photos in the second row, I choose Add to favorites and pick a spot above.

| Choosing a replacement for VLC | Picking a spot for Photos |
|---|---|
| [![Choosing a replacement for VLC](gallery/replace-en.jpg)](gallery/replace-en.jpg) | [![Picking a spot for Photos](gallery/pin-en.jpg)](gallery/pin-en.jpg) |

**Uninstalling an app.** Moving a tile keeps the app installed. Uninstall app opens a warning with Cancel selected. If I continue, Android asks for final confirmation. Uninstalling can erase the app’s local data.

[![VLC uninstall warning with Cancel selected](gallery/remove-en.jpg)](gallery/remove-en.jpg)

<a name="center"></a>

## What I use the gear icon for

From the first row I press <kbd>Up</kbd>, then <kbd>OK</kbd> on the gear next to Wi-Fi. Here I can change PanoramaTV’s language while keeping the TV’s language as it is.

| Control Center | Interface language |
|---|---|
| [![Control Center](media/center-en.jpg)](media/center-en.jpg) | [![Interface language](gallery/language-en.jpg)](gallery/language-en.jpg) |

To get back to an app, I open Recent apps. This shows what I’ve launched from PanoramaTV. It can’t tell me what’s still running. If I need to stop an app, the second option takes me to its Android app info page.

| Launch history | Open VLC or go to its Android settings |
|---|---|
| [![Launch history](gallery/recent-en.jpg)](gallery/recent-en.jpg) | [![Open VLC or go to its Android settings](gallery/recent-action-en.jpg)](gallery/recent-action-en.jpg) |

<a name="remote"></a>

## How I set up the remote

There are two similar entries in Control Center. I use Remotes & accessories to pair a Bluetooth remote and Remote buttons to change what a key does.

| Pairing devices | Button assignments in build 2 |
|---|---|
| [![Pairing devices](gallery/accessories-en.jpg)](gallery/accessories-en.jpg) | [![Button assignments in build 2](media/buttons-en.jpg)](media/buttons-en.jpg) |

**Netflix.** I select the button by name, choose an app and press Save. I’m using VLC as an example. Setup only needs the remote. If Android asks how to open the link, [I try it once first](REMOTE-EN.md#netflix).

| Apps for Netflix | Confirming VLC |
|---|---|
| [![Apps for Netflix](gallery/netflix-targets-en.jpg)](gallery/netflix-targets-en.jpg) | [![Confirming VLC](media/netflix-en.jpg)](media/netflix-en.jpg) |

<a name="prime"></a>

## How I tested Prime Video

On my Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) running Android TV 9 firmware PI.3933, Prime Video appears just below Netflix. The shortcut is off by default. Other firmware may not show this option.

| Netflix is set, Prime Video is free | Prime Video → Choose action |
|---|---|
| [![Netflix is set, Prime Video is free](gallery/netflix-saved-en.jpg)](gallery/netflix-saved-en.jpg) | [![Prime Video → Choose action](gallery/prime-en.jpg)](gallery/prime-en.jpg) |

I chose mpv for these menu screenshots. The name was saved and the shortcut stayed off.

| Selecting mpv | App saved, no log access yet |
|---|---|
| [![Selecting mpv](gallery/prime-targets-en.jpg)](gallery/prime-targets-en.jpg) | [![App saved, no log access yet](gallery/prime-chosen-en.jpg)](gallery/prime-chosen-en.jpg) |

The next step needs a computer. Granting **READ_LOGS** via ADB gives access to the system log, which can include entries from other apps. After granting access, I reopen Prime Video and select Turn on. Until reboot lasts only while the process runs. Autostart is a separate choice.

| After granting access → Turn on | Until reboot or autostart |
|---|---|
| [![After granting access → Turn on](gallery/prime-ready-en.jpg)](gallery/prime-ready-en.jpg) | [![Until reboot or autostart](gallery/prime-modes-en.jpg)](gallery/prime-modes-en.jpg) |

**On the actual box I tested YouTube.** I pressed Prime Video once in PanoramaTV and once in Android settings. Each press opened YouTube immediately, exactly once. Afterwards I turned off the shortcut and separately revoked access. [Step-by-step setup](REMOTE-EN.md#prime) · [Revoke access](REMOTE-EN.md#prime-off) · [Test conditions](RESULTS-EN.md#build2).

<a name="gestures"></a>

## If your remote has a spare button

I open Map a button and press a spare key. If the box passes the key to PanoramaTV, I can choose a gesture. Here I’m setting up a short press of the red button.

| Waiting for a key | Short, long or double press |
|---|---|
| [![Waiting for a key](media/learn-en.jpg)](media/learn-en.jpg) | [![Short, long or double press](media/gestures-en.jpg)](media/gestures-en.jpg) |

I can choose Recent apps instead of a single app. These shortcuts [work on the home screen](REMOTE-EN.md#spare) with menus and screensavers closed.

[![Choosing an action for the red button](gallery/action-en.jpg)](gallery/action-en.jpg)

<a name="savers"></a>

## What happens when I put the remote down

I open Screensaver in Control Center to set the idle time. In the gallery I pick a scene and select Preview. If I like it, I go back and choose Set as default.

| Start after three minutes | Ten screensaver options |
|---|---|
| [![Start after three minutes](gallery/timing-en.jpg)](gallery/timing-en.jpg) | [![Ten screensaver options](media/gallery-en.jpg)](media/gallery-en.jpg) |

I like the captions in Places. When a waterfall catches my eye, I can see where it is. The 14 built-in photos work offline. I can turn on Wikimedia downloads separately.

| Places · Kuang Si Falls, Laos | By calendar · a scene for today’s date |
|---|---|
| [![Places · Kuang Si Falls, Laos](media/places-en.jpg)](media/places-en.jpg) | [![By calendar · a scene for today’s date](gallery/by-calendar-en.jpg)](gallery/by-calendar-en.jpg) |

By calendar follows the date on the box. It plays New Year from December 15 through January 14. I can also pick any season by hand, even winter in the middle of summer.

| Spring · Pryor’s Wood | Summer · coastal lagoon |
|---|---|
| [![Spring · Pryor’s Wood](gallery/season-0-en.jpg)](gallery/season-0-en.jpg) | [![Summer · coastal lagoon](gallery/season-1-en.jpg)](gallery/season-1-en.jpg) |

| Autumn · Loch Tummel | Winter · Karula |
|---|---|
| [![Autumn · Loch Tummel](gallery/season-2-en.jpg)](gallery/season-2-en.jpg) | [![Winter · Karula](gallery/season-3-en.jpg)](gallery/season-3-en.jpg) |

<a name="device"></a>

## Four captures from my Xiaomi Mi Box S (MIBOX4, MDZ-22-AB)

I captured these on my **Xiaomi Mi Box S (MIBOX4, MDZ-22-AB) · Android TV 9 · PI.3933** while testing PanoramaTV 1.0.0 build 1. I kept the original captures, including the Québec caption. On the TV the koi swim, the planets orbit and snow falls outside the cabin window.

| Koi pond | Solar system |
|---|---|
| [![Koi pond](gallery/mibox-pond.png)](gallery/mibox-pond.png) | [![Solar system](gallery/mibox-orbit.png)](gallery/mibox-orbit.png) |

| Winter cabin | New Year · Québec in By calendar mode |
|---|---|
| [![Winter cabin](gallery/mibox-cabin.png)](gallery/mibox-cabin.png) | [![New Year · Québec in By calendar mode](gallery/mibox-calendar.png)](gallery/mibox-calendar.png) |

<a name="home-button"></a>

## How I tested the Home button

I started by opening PanoramaTV from Google’s apps list. On my firmware, Home still took me back to Google after I selected PanoramaTV. I checked the way back and temporarily disabled the stock launcher. Home then opened PanoramaTV from VLC and Android settings, even after a reboot. At the end of the test I restored Google. PanoramaTV stayed in the apps list.

**[Start from scratch](INSTALL-EN.md)** · [Set as home](INSTALL-EN.md#home) · [Restore Google](INSTALL-EN.md#restore) · [Test results](RESULTS-EN.md#home-test)

[Photos, scenes and icon credits](MEDIA.md) · [Back to the gallery](#home) · [Overview](../README-EN.md)
