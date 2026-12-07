# Storage and Industry, Phase 3 (Machines and upgrades) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans.

**Goal:** The Hearth Smelter and Mechanical Press as working blocks: fire-box fuel, the upgrade side panel with its
four upgrades, vanilla-style screens, furnace-style hopper faces, and Create-like motion and light. Previews come from
the real game via a dev recording command.

**Spec:** `docs/superpowers/specs/2026-12-07-storage-and-industry-foundation-design.md` (goals 4, 5, 7; Phase 3 row).

## Global Constraints

- Speed: each x1.5 faster, fuel x1.3 faster (max 4). Parallel: +1 lane each (max 4, 5 lanes, smelter only).
  Efficiency: fuel lasts x1.25 each (max 4). Auto-output: pushes results into a neighbouring container (max 1).
- Faces like a vanilla furnace: top = inputs, sides = fuel, bottom = outputs. Upgrades and dies only by hand.
- Machines sleep when there is no fuel or no work (no per-tick scanning when idle).
- Everything fits inside one block. Screens: vanilla gray, the approved v5 mock-ups.
- Motion (user): press head on a smooth eased curve interpolated per frame (quick stamp, hold with a dust puff, slow
  rise), gear turning, item visible and squashing; smelter lights its surroundings, flickering ports, chimney smoke,
  spinning gear, dark and still without fuel.

## Review Focus

1. Removing Parallel upgrades while side lanes still hold items: the items stay reachable and nothing is lost.
2. Breaking a machine drops every stack, upgrades included.
3. Shift-clicking into and out of the screen lands items in sensible slots (fuel to fuel, smeltables to inputs,
   upgrades to the panel), never into a hidden slot.
4. Ember Charge burn length with Efficiency and Speed: the numbers on the bench match the formula.
5. Synced values stay under the 16-bit limit of container data (send per-mille, not raw ticks).

## Tasks

1. Container block entities (vanilla `WorldlyContainer`): smelter slots 0-4 inputs, 5-9 outputs, 10 fuel, 11-14
   upgrades; press slots 0-2 inputs, 3 die, 4 fuel, 5 output, 6-8 upgrades. Shared fire-box and upgrade maths.
2. Blocks: facing, LIT, light 13 when lit, drops contents, tickers on both sides (client tick only animates).
3. Menus with the upgrade panel slots (`Slot#isActive` follows the panel and the lane count) and synced data.
4. Screens and GUI textures from `tools/industry_art/v5/gui.py`.
5. Models: static JSON from the approved part lists; moving parts (press head, gears) as extra models drawn by
   block-entity renderers; item on the bed; particles and sounds.
6. Dev recording: client command `/aofi_record <seconds>` saves frames from the main render target.
7. Bench: throughput 0-4 Speed and 0-4 Parallel, fuel use with Efficiency, Auto-output into a chest, hopper faces.
