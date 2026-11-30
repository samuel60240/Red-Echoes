# Project Requirements Document: Red Echoes

This document defines the **Functional Requirements** and the complete classification of the **Non-Functional Requirements** for the 3D adventure and investigation video game **Red Echoes**, following the standard software engineering hierarchy.

---

## 1. Non-Functional Requirements

```
                       ┌─────────────────────────┐
                       │   Non-functional        │
                       │   requirements          │
                       └────────────┬────────────┘
         ┌──────────────────────────┼──────────────────────────┐
┌────────┴────────┐        ┌────────┴────────┐        ┌────────┴────────┐
│     Product     │        │ Organizational  │        │    External     │
│  requirements   │        │  requirements   │        │  requirements   │
└────────┬────────┘        └────────┬────────┘        └────────┬────────┘
```

---

### 1.1 Product Requirements

       
#### A. Efficiency Requirements
**Performance Requirements:**
    * The game must maintain a stable framerate of at least **30 FPS** on mid-range hardware configurations.
    * The initial map loading time must not exceed **10 seconds**.
**Space Requirements:**
    * The total installation size on disk must not exceed **15 GB**.
    * RAM usage must stay within a limit of **8 GB** during standard execution.

#### B. Usability Requirements
    * The user interface (HUD) must be minimalist to encourage immersion in the alien environment.
    * The game controls must be configurable for both keyboard/mouse and controller (gamepad).
    * The interface must support texts and subtitles in Italian and be extensible, so as to ensure internationalization.
    * The game must be able to run completely **offline** without requiring a constant internet connection.

#### C. Reliability Requirements
    * In the event of a sudden shutdown, the system must restore the last valid checkpoint without corrupting the save file.
#### D. Protection Requirements
    * The system must be resistant to file corruption.
### 1.2 Organizational Requirements

    ### A. Environmental Requirements
    
        *Windows 10/11
        *MacOS
        *Java Virtual Machine

          
    ### B. Operational Requirements
        **The team must organize development in sprints following the agile methodology
    ### C. Development Requirements
        
        **Graphics pipeline:** Blender is used for modeling and texturing the terrain modules.
        **Programming language: Java. Development software: IntelliJ IDEA, BlockBench, Blender, git.
### 1.3 External Requirements

    ### Legal Requirements
        *Free assets for building the project, with licenses that allow their use, modification and commercialization. 
---











<!---
## 2. Functional Requirements

Functional requirements define the behaviors, actions and features that the system must perform:

* **FR-01 (Exploration and Navigation):** The system must allow the player to move the astronaut within the 3D environment of Kepler-186f, handling collisions with the terrain, vegetation and obstacles.
* **FR-02 (Collecting Clues and Items):** The player must be able to interact with scene elements to collect audio recordings, text documents and logs from the previous expedition.
* **FR-03 (Scientific Tools):** The system must provide the player with tools to scan the environment, analyze the reddish vegetation and detect anomalies or signals.
* **FR-04 (Puzzle Solving):** The game must check the progress of environmental puzzles based on the information and items collected.
* **FR-05 (Save Management):** The game must allow manual and automatic saving of the player's state (position, inventory, clues found).
* **FR-06** The system must prevent access to a locked area until the unlock condition is met.
* **FR-07** If the player tries to access a locked area, the system must show feedback.
* **FR-08** The system must allow returning to previously visited areas.
* **FR-09** The system must keep the unlock information even after the save is reloaded.
* **FR-10** The system provides 2 difficulty levels: Easy allows enabling a visual mode that highlights interactable objects; Hard provides no help at all.
* **FR-11** The system randomizes the spawn of interactable elements.

-->

*Requirements Analysis Document for Red Echoes.*
