# Kinnect

SMD Assignment 1 — the 23 screens of the Kinnect UI (`app/src/main/keepRules/Kinnect_UI.pdf`) built as an Android app in Kotlin with XML layouts.

| | |
|---|---|
| Student | Shahzaib Khan |
| Roll number | i230850 |
| Section | A |
| Package | `com.shahzaibkhan.i230850` |
| Min / target SDK | 24 / 37 |

## Build and run

Open the project in Android Studio and run the `app` configuration, or from a terminal:

```
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Screens

Every screen is its own activity and can be reached from the launcher by tapping through the app.

| # | Screen | Activity | How to get there |
|---|---|---|---|
| 01 | Splash | `SplashActivity` | Launcher (opens Log in automatically) |
| 02 | Log in | `LoginActivity` | After the splash |
| 03 | Sign up | `SignUpActivity` | Log in → Create new account |
| 04 | Home | `HomeActivity` | Log in → Log in (or the recent-login card) |
| 05 | Reaction picker | `ReactionPickerActivity` | Home → long-press Like on a post |
| 06 | Comments | `CommentsActivity` | Home → Comment, or "86 comments" |
| 07 | Create post | `CreatePostActivity` | Home → "What's on your mind?" |
| 08 | Photo picker | `PhotoPickerActivity` | Create post → Photo/video |
| 09 | Camera | `CameraActivity` | Home → Create story, or Create post → Camera |
| 10 | Story editor | `StoryEditorActivity` | Camera → shutter |
| 11 | Story viewer | `StoryViewerActivity` | Home → Omar Farooq's story |
| 12 | Your story | `YourStoryActivity` | Story editor → Your story / Close friends / arrow |
| 13 | Search | `SearchActivity` | Search button on the top bar |
| 14 | Friends | `FriendsActivity` | Friends tab |
| 15 | Profile | `ProfileActivity` | Home → your avatar, or Menu → your profile card |
| 16 | Edit profile | `EditProfileActivity` | Profile → Edit profile |
| 17 | Other profile | `OtherProfileActivity` | Search → a person, Friends → a request's avatar or name, or Omar's name on his story |
| 18 | Notifications | `NotificationsActivity` | Bell tab |
| 19 | Menu | `MenuActivity` | Menu tab |
| 20 | Chats | `ChatsActivity` | Chats button on the top bar |
| 21 | Chat | `ChatActivity` | Chats → any conversation (Aisha Khan's is the one in the design) |
| 22 | Voice call | `VoiceCallActivity` | Chat → phone button |
| 23 | Marketplace | `MarketplaceActivity` | Marketplace tab |

## Tests

Two Espresso tests in `app/src/androidTest/.../NavigationFlowTest.kt`:

- **Home → Comments → back to Home**
- **Log in → Menu → Log out**, checking that Log in is the only screen left (Back closes the app)

Run them in Android Studio (right-click the file → Run) on an emulator or device, or with `./gradlew connectedDebugAndroidTest`.

## Notes

- Photos are vector illustrations (`res/drawable/img_*.xml`) so the app needs no image assets or network access.
- Back always returns to the previous screen; the Home tab returns to the existing Home, and Log out clears the back stack.
- Fonts are Figtree (`res/font`); colours and shared styles live in `res/values/colors.xml` and `res/values/themes.xml`.
- The tab bar and top bar shared by Home, Friends, Marketplace, Notifications and Menu are in `include_tab_bar.xml` / `include_tab_top_bar.xml` and are wired by `TabBar.kt`.
- All content (names, posts, messages) is sample data; nothing is stored or sent anywhere.
