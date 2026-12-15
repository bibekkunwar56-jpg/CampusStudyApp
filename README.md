# StudySync (CampusStudyApp)

**Developer:** Kunwar Bibek (Student ID: 2025621097)  
**Course:** Mobile App Application [C] (JEIU)

## Overview
StudySync is a native Android application built with Kotlin, XML Views, Material Design 3, Room Persistence Library, and MVVM architecture. It helps university students organize campus study groups and track academic assignments offline.

## Key Features
1. **Student Dashboard (`MainActivity`)**: Displays student profile details, live active study group count, and real-time pending task count.
2. **Study Group Management (`StudyGroupsActivity`)**: Create custom study groups (title, category, capacity, description), view full group details, join groups, and delete groups.
3. **Assignment & Task Tracker (`TasksActivity`)**: Add assignments with due dates, toggle status between `Pending` and `Completed` with color-coded badges, and delete completed tasks.

## Tech Stack & Architecture
- **Language:** Kotlin
- **Architecture:** MVVM (`CampusViewModel`, `CampusRepository`, `LiveData`, `Flow`)
- **Database:** Room Persistence Library (`AppDatabase` v2 with `StudyGroupEntity`, `TaskEntity`, `UserEntity`)
- **UI:** XML Layouts, ViewBinding, Material 3 Cards & Dialogs, `RecyclerView` with `ListAdapter`

## How to Run
1. Open the `CampusStudyApp` folder in **Android Studio**.
2. Allow **Gradle Sync** to finish.
3. Select an Android Emulator or physical device (API 24+) and click **Run (`Shift + F10`)**.
