# 5.12.13 — the 5.12.12 fixes on the iPhone-style redesign

Version code **50**, branch **main**, January 1, 2027.

The source of 5.12.12 (version code 49, on Google Play since October 2026) never reached this repository. Its
fixes were written again here from its release notes, on top of the redesign. The database is unchanged (schema
10, the same identity hash as in the published 5.12.12), so updating keeps all local data.

## Details and My List

- Titles opened from My List are looked up by their MyAnimeList id, show at once from the list entry and refresh
  in the background. MyAnimeList's public record answers when the other sources cannot.
- Cache cleanup keeps the details of tracked titles.

## Loading

- A dropped connection is retried once. Schedule and season requests get more time, and a source that was down is
  tried again after minutes.
- A refreshed week drops cancelled broadcasts, seasons load every page, later search pages come from the same
  source and changing seasons clears the previous titles.

## Sources, browser and notifications

- The starting watch sources are offered once, a failed save keeps the editor open, and the in-app browser has
  reload and an error page.
- In-app browser links for titles of more than one word opened a black screen: the address was decoded twice.
  Found while checking the release build.
- Removed alerts are not raised again, and signing in to another account clears the previous history.

## Personal tools

- Adding an episode never lowers a count, watch hours use the user's episode durations and daily tools roll over
  at midnight.

## Not carried over

The Play build of 5.12.12 has Play's automatic installer check, which Google adds to the bundle. It is a Play
Console setting and not part of this source.

## Validation

- 239 unit tests pass and `lintDebug` reports 0 errors (96 warnings, as before).
- Instrumented suite on an API 36 emulator: 139 of 140 passed in one run. The remaining test,
  `relatedFinderFiltersAndOpensLoadedAnimeInOneSheet`, depends on keyboard dismissal timing and passed three times
  out of three on its own.
- Signed release build on the same emulator: onboarding, schedule, details, season list, search, deleting every
  watch source, the browser error page and the changelog. The in-app browser fixes came out of this check and were
  verified on the rebuilt APK; the instrumented suite was run before them.
