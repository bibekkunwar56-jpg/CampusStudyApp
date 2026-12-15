# StudySync (CampusStudyApp)

**Developer:** Kunwar Bibek (Student ID: 2025621097)  
**Course:** Mobile App Application [C] (JEIU)  
**GitHub:** https://github.com/bibekkunwar56-jpg/CampusStudyApp

## Overview
StudySync is an offline-first native Android app built with Kotlin, XML Views, Material 3, Room Database, and MVVM architecture for multi-student study group collaboration, group chat, and assignment tracking.

## Key Features
1. **Multi-Student Login & Dashboard (`MainActivity`)**: Switch student accounts (`Switch Student / Login`) with persistent session storage, track live counters (Groups, Pending, Done), and load sample campus data in one tap.
2. **Study Group Hub & Merge (`StudyGroupsActivity`)**: Search groups in real time, filter by category (`All`, `Programming`, `Language`), create groups, and **Merge 2 Study Groups** from different students into one combined team.
3. **Group Workspace & Discussion Chat (`GroupDetailActivity`)**: Tap any study group card to join/leave the roster, chat live with group members (stamped with student name, ID, and timestamp), assign shared group tasks, and edit or delete the group.
4. **Assignment Tracker (`TasksActivity`)**: Filter assignments by status (`All`, `Pending`, `Done`) or toggle **`My Tasks`** for the active student, add tasks, and mark tasks completed.

## How to Run
Open `CampusStudyApp` in Android Studio, wait for Gradle Sync, and click **Run (`Shift + F10`)** on an API 24+ emulator or device.
