# Contributing to Red Echoes

Thank you for your interest in **Red Echoes**! This document explains how to
take part in the project: propose optimizations, design ideas, new story
chapters, or report and fix bugs.

> *"Every detail could be a clue."* This applies to reports too:
> the more precise they are, the easier they are to work on.

---

## Table of Contents
1. [Getting started](#getting-started)
2. [Git workflow](#git-workflow)
3. [Optimization proposals](#optimization-proposals)
4. [Design proposals](#design-proposals)
5. [Story chapter proposals](#story-chapter-proposals)
6. [Reporting and reviewing bugs](#reporting-and-reviewing-bugs)
7. [Pull Request review](#pull-request-review)
8. [Security](#security)

---

## Getting started

1. Read the [README](README.md) to learn about the story, the setting and the structure of the 3D modules.
2. Clone the repository:
   ```
   git clone <repository-url>
   ```
3. Install the tools used by the project: **Blender** and **Python**
   (use the same versions as the rest of the team, as specified by the project manager).
4. Before starting any work, check the open **Issues**: someone might
   already be working on it. If there is none, open a new one.

---

## Git workflow

- **Do not commit directly to `main`.**
- Create a branch for each change, with a name that describes its purpose:

  | Type of work      | Branch example                    |
  |-------------------|-----------------------------------|
  | Optimization      | `opt/reduce-forest-polygons`      |
  | Design            | `design/rocky-module`             |
  | Story             | `story/chapter-2`                 |
  | Bug fix           | `fix/misaligned-path`             |

- Write clear commit messages in Italian, in the past tense:
  `Aggiunto modulo lago`, `Corretto allineamento del sentiero`.
- When the work is done, open a **Pull Request** linked to the Issue
  (write `Closes #number` in the description).
- Do not commit Blender temporary files (`.blend1`, `.blend2`): they must be listed in `.gitignore`.

---

## Optimization proposals

The goal is to make the game **lighter**, both to download and to run.
Open an Issue with the `optimization` label and describe:

- **What** you want to optimize (model, texture, script, file structure).
- **Why**: the current problem (e.g. file too large, slowdowns).
- **How**: the proposed solution.
- **Measured result**: before and after values, if possible
  (file size, polygon count, FPS).

Ideas to work on:

- **3D models**
  - reduce the polygon count with the *Decimate* modifier
  - use levels of detail (**LOD**): simplified models for distant objects
  - remove hidden faces or faces never visible to the player
- **Vegetation**
  - use **instances** (*linked duplicates*) for repeated trees and bushes,
    instead of independent copies
  - replace distant vegetation with textured planes (*billboards*)
- **Textures**
  - reduce the resolution where it is not needed (e.g. 1K instead of 4K for small objects)
  - combine multiple textures into a single **atlas**
  - prefer compressed formats
- **Modules (Tiles)**
  - reuse the same elements across different tiles
  - load only the modules close to the player
- **Repository**
  - consider **Git LFS** for `.blend` files and the heaviest textures
  - remove assets that are no longer used

---

## Design proposals

To propose new environments, objects or visual changes, open an Issue with
the `design` label. Attaching an image (sketch, render or reference) helps a lot.

Every proposal should respect the visual identity of the project:

- **Reddish vegetation**, consistent with the light of Kepler-186f's red dwarf.
- **Natural elements**: bodies of water, streams and lakes.
- **Abandoned scientific architecture**: modular structures, research stations, logistics bridges.

### Rules for new modules (Tiles)

- Respect the **standard tile dimensions** agreed upon by the team.
- The **common path** must enter and exit at the same points as in the other modules,
  so that tiles connect to each other.
- Consistent file names: `tile_<type>.blend` (e.g. `tile_forest.blend`, `tile_lake.blend`).
- State in the proposal whether the module is meant for a **puzzle** or a **story event**.

### Proposal template

```
Title: [Design] Proposal name
Type: new module / object / visual change / interface
Description: what you want to add or change
Role in the game: exploration / puzzle / narrative
References: attached images or sketches
```

---

## Story chapter proposals

The plot of Red Echoes is built chapter by chapter. Anyone who wants to propose
a continuation of the story should open an Issue with the `story` label.

### Fixed points to respect

- The protagonist is the **astronaut** sent to investigate the missing expedition.
- The narrative is based on **clues**: documents, audio recordings and scientific samples.
- **Contradictory information** must emerge that casts doubt on the official version.
- The story converges toward a **final choice** with **two possible endings**:
  each chapter should help set up that choice.

### Proposal template

```
Title: [Story] Chapter N – Working title
Summary: what happens, in a few lines
Setting: modules involved (plain, forest, lake, rocky, structure)
Clues introduced: documents, audio, samples
Puzzles: any environmental puzzles
Link to the endings: which ending it makes more likely or which doubts it raises
```

Proposals are discussed in the Issue before being written in their final
form, so that the timeline of events stays consistent.

---

## Reporting and reviewing bugs

### Reporting a bug

Before opening a new Issue, check that the bug has not already been reported.
Then open an Issue with the `bug` label and include:

```
Title: [Bug] Short description
Description: what happens
Steps to reproduce:
  1. ...
  2. ...
Expected behavior: what should happen
Actual behavior: what happens instead
Screenshots or video: if useful
Environment: operating system, Blender / Python version
```

### Severity

To help set priorities, indicate the severity:

| Level      | Meaning                                                  |
|------------|----------------------------------------------------------|
| `critical` | the game freezes, does not start, or data is lost        |
| `high`     | an important feature does not work                       |
| `medium`   | annoying problem, but there is a workaround              |
| `low`      | graphical or text detail                                 |

### Fixing a bug

1. Assign the Issue to yourself (or leave a comment) to avoid duplicate work.
2. Create a `fix/<description>` branch.
3. Fix the problem and check that it does not create new ones.
4. Open a Pull Request that explains the cause of the bug and the adopted solution.

---

## Pull Request review

Every Pull Request must be **reviewed by at least one other team member**
before merging. The reviewer checks that:

- the change does what it claims and is linked to an Issue;
- the 3D modules respect the dimensions, the common path and the naming conventions;
- there are no unnecessary, temporary or overly heavy files;
- the Python scripts work and are readable;
- the story stays consistent with the chapters already approved.

Review comments must be constructive: criticize the work, not the person.

---

## Security

For security issues **do not open a public Issue**: follow the instructions
in [SECURITY.md](SECURITY.md).

---

*Every contribution, big or small, helps shed light on what happened on Kepler-186f.*
