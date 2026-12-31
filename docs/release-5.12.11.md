# 5.12.11 — iPhone-style redesign, new icon, alerts that clear themselves

Version code **48**, branch **main**, December 31, 2026.

## Alerts

- Opening an anime, or marking its alert as read, removes the notification from the status bar.

## Icon

- A calendar page with cat ears and anime eyes, on the launcher, splash screen, notifications and the store
  listing. `play-store-assets/generate_assets.py` draws the Android vectors and the store images from one source.

## Look

- Inter (SIL Open Font License, `app/licenses/Inter-OFL.txt`) on the iPhone's type scale.
- Grouped grey pages with borderless white cards, or charcoal cards on near black. The 15 palettes now choose the
  accent only. An outline returns when stronger contrast is turned on.
- Schedule: the date above a large title, a calendar-style week, shortcut tiles, a picture card for the next
  broadcast and one grouped list for the rest. Recently changed anime are a poster shelf.
- Details: artwork, centred poster and title, a strip of facts, watch sources as a list and round portraits.
  A title bar appears once the artwork has scrolled away.
- Search, My List, the season list, Settings and list tools use grouped rows. Settings rows carry their current
  value at the end.
- Capsule buttons, search fields, segmented controls and tab bar; the iPhone's switch.
