# MealMate — recipe and grocery list app (Android, Java)

A university project (BSc Computer Systems Engineering, University of Sunderland, module CET343 Android Mobile Development, 2025).

MealMate lets a user save their own recipes, plan meals and keep a grocery list. Each user's data is private to their account.

## Features
- **Sign up and log in** with Firebase Authentication
- **My recipes:** create and view recipes, with an image loaded from a URL
- **Flexible recipe form:** add as many ingredients and steps as you need ("Add ingredient", "Add instruction")
- **Grocery list:** add items, mark them done; **swipe right to delete** (only items already marked done can be removed, so nothing active is deleted by accident)
- **Share** a recipe or list by SMS through Android intents

## How it's built
| Part | Used |
| --- | --- |
| Language | Java |
| UI | Activities and fragments, Material Design |
| Data | Cloud Firestore (NoSQL), one path per user with sub-collections for recipes and grocery items |
| Login | Firebase Authentication |
| Images | Picasso (load and cache from URLs) |
| Build | Gradle (Kotlin DSL) |

Main screens: `LoginActivity`, `RegisterActivity`, `MainActivity`, `MyRecipesFragment`, `CreateRecipeActivity`, `RecipeDetailActivity`, `GroceryListFragment`, `CreateGroceryActivity`, `MyItemsFragment`.

## Run it
1. Open the folder in Android Studio.
2. Create your own Firebase project, add an Android app with package `com.oakkaroo.mealmate`, enable Email/Password sign-in and Firestore.
3. Download your `google-services.json` into `app/` (it is not in this repo on purpose).
4. Build and run on an emulator or a phone.

## Notes
- Firebase config files and local paths are excluded from the repo.
- Written as coursework; the report covered platform choice, storage, layout, a test plan and Material Design.
