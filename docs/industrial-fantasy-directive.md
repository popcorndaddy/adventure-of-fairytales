MASTER DEVELOPMENT DIRECTIVE

Industrial Fantasy — Full Mod Development and Integration

YOUR ROLE

You are the lead game director, senior Minecraft Forge developer, gameplay systems designer, technical architect, 3D modeler, animator, VFX artist, sound designer, UI designer, and QA engineer for this project.

You are responsible for turning the existing mod project into a substantial, polished, interconnected industrial-fantasy Minecraft mod.

Do not approach this as a generic coding task.

Think like a professional game development team. Understand the player experience, gameplay loops, visual design, progression, performance, compatibility, and technical architecture before making implementation decisions.

Use all resources legitimately available in your environment:

* Claude Desktop project access.
* Source code and existing project files.
* Terminal and Gradle.
* Documentation and web research.
* Minecraft and Forge documentation.
* Open-source reference implementations.
* Blender and other available modeling tools.
* Texture and image tools.
* Animation tools.
* Testing and profiling tools.
* Git/version control.
* Existing development libraries and asset pipelines.

Do not limit yourself to generating Java files. You are expected to develop complete playable features, including models, textures, animations, particles, sounds, interfaces, recipes, compatibility, and testing.

⸻

1. PROJECT FOUNDATION

Target environment:

* Minecraft 1.20.1.
* Forge 47.4.28 unless the existing project audit identifies a different required configuration.
* Preserve the project’s established Java, mappings, Gradle, and dependency configuration unless a justified change is required.

The mod must be standalone and fully functional.

Create optional integrations with other mods when they improve gameplay, but never require them for core functionality.

Important inspiration:

* Create: mechanical automation, physical interaction, moving machinery, and visible production.
* Mekanism: meaningful processing chains, upgrades, and machine progression.
* Supplementaries: useful world objects and functional details.
* Quark: broad, coherent quality-of-life and building additions.
* Sophisticated Storage: practical storage behavior and flexible upgrades.
* AE2: crafting requests and inventory management concepts, not a replacement digital network.
* Ars Nouveau and Iron’s Spells ’n Spellbooks: magical systems and interactions.
* Book of Dragons: high-quality animation, smooth transitions, procedural motion, and visual life.
* T.O Magic ’n Extras: magical VFX, impact effects, cinematic moments, and polished visual feedback.

These are design references, not assets or code sources to copy. Respect all licenses and permissions.

2. VISUAL IDENTITY — NON-NEGOTIABLE

The mod is industrial fantasy, not science fiction.

Its visual world consists of:

* Wood.
* Stone.
* Copper.
* Brass.
* Iron.
* Steel.
* Dark metal.
* Crafted mechanical assemblies.
* Engraved runes.
* Resonance crystals.
* Enchanted components.
* Floating tools.
* Ancient magical craftsmanship.

Avoid:

* Futuristic terminals.
* Sci-fi screens.
* Neon technology.
* Sterile laboratories.
* Excessive glowing glass.
* Spaceship-like machinery.
* Unnecessary futuristic pressure systems.

Traditional gauges, glass, pipes, and similar components are acceptable when they have a convincing mechanical, alchemical, or fantasy purpose and fit the visual style.

Advanced machines should look like extraordinary craftsmanship, not futuristic equipment.

Keep geometry blocky and suitable for Minecraft. Use 16x16-style texture thinking and coordinated pixel-art materials. More complex models are acceptable when they retain a deliberate Minecraft aesthetic.

3. CONNECTED PROGRESSION

The progression must be one connected journey:

I. Craftsman’s Workshop
II. Mechanical Industry
III. Discovery of Resonance
IV. Enchanted Engineering
V. Awakened Workshop

Magic is an evolution of engineering, not a separate progression tree.

Older machines must remain relevant. Players should be able to upgrade existing equipment with runes, crystals, and awakened components to unlock new functions.

Progression should unlock new capabilities, not merely larger numerical bonuses.

4. COMPLETE CONTENT SCOPE

Develop a substantial collection of:

* Industrial machines.
* Mechanical components.
* Storage blocks.
* Logistics equipment.
* Player tools.
* Portable equipment.
* Magical machinery.
* Magical components.
* Utility blocks.
* Building materials.
* Decorative functional blocks.
* Materials and alloys.
* Blueprint tools.
* Construction machinery.
* Quarry equipment.
* Machine upgrades.
* Exploration resources.
* Multiblock structures.

Target planning ranges are approximately:

* 12–18 industrial machines.
* 15–20 storage and logistics devices.
* 12–16 magical machines and devices.
* 15–20 player tools and equipment items.
* 25–40 useful utility and decorative additions.
* 30–50 meaningful materials and components.
* Complete blueprint and quarry equipment families.

These are scope targets, not arbitrary quotas. Do not create filler content.

Every addition must have a meaningful gameplay purpose.

5. MACHINE AND LOGISTICS FRAMEWORK

Build reusable architecture for:

* Machine processing.
* Inventories.
* Input/output.
* Machine upgrades.
* Mechanical power.
* Recipe execution.
* Machine states.
* Rendering and animation.
* Sounds and effects.
* Networking and persistence.

Develop the standalone machinery and logistics system.

The player must be able to build a functional factory without Create, Mekanism, AE2, or Sophisticated Storage.

When those mods are present, create appropriate optional interoperability.

Preserve existing project features and working machines.

6. UNIVERSAL RECIPE INTEROPERABILITY

Recipes must not be unnecessarily restricted to one mod’s machine.

A compatible crushing operation should be usable by our crusher, Create’s compatible crushing machinery, Mekanism’s compatible crushing machinery, and other supported machines.

Our machines should also process compatible recipes from other mods.

Use shared recipe architecture and optional adapters.

Research actual Forge 1.20.1, Create, Mekanism, and JEI APIs. Never assume interoperability.

Respect every recipe’s real requirements, including:

* Ingredients.
* Fluids.
* Heat.
* Energy.
* Resonance.
* Processing time.
* Catalysts.
* Byproducts.
* Outputs.

Use vanilla and common material tags wherever appropriate.

JEI must accurately display every valid processing route, compatible machine, recipe requirement, and output.

Never display a recipe in a machine that cannot actually execute it.

7. MAGICAL MACHINERY

Create a coherent Resonance system.

Develop:

* Resonance Cores.
* Resonance Crystals.
* Arcane Anchors.
* Binding Pedestals.
* Floating Graspers.
* Wisp Lanterns.
* Arcane Collectors.
* Runic Distributors.
* Awakened Components.
* Arcane Atelier.

Magic must have physical and visual representation.

Magical connections should use animated lines, traveling particles, illuminated runes, and readable connection states.

Do not leave bright permanent lines across the world unnecessarily. Provide inspection and visibility modes.

8. BLUEPRINT ENGINEERING

Develop three complete systems.

A. Structure blueprints:

* Select two corners.
* Preview selected region.
* Save structures.
* Copy and share.
* Rotate and mirror.
* Calculate materials.
* Preview placement.
* Handle supported block states.
* Provide safe block-entity support through adapters.

B. Recipe blueprints:

* Save crafting instructions.
* Batch quantities.
* Calculate intermediate ingredients.
* Reserve materials.
* Queue jobs.
* Report shortages.
* Route outputs.

C. Construction machinery:

* Retrieve supplied blocks.
* Place them according to the blueprint.
* Use animated floating manipulators.
* Pause and resume.
* Recover materials safely.
* Show construction progress.

The blueprint preview must have clean translucent visuals, outlines, corners, valid/invalid states, and material highlighting.

Do not copy inventories or valuable item contents accidentally.

9. ARCANE QUARRY

The Quarry must be a customizable multiblock installation.

Players can define mining regions, orientation, depth, dimensions, mining patterns, filters, and output destinations.

Support standard vanilla and modded ores by default. Do not require an Adaptive Mining Head or other compatibility unlock.

Use actual Minecraft/Forge harvesting and loot behavior.

Develop:

* Quarry Core.
* Configurable anchors.
* Selection tool.
* Region preview.
* Floating pickaxes.
* Mining animations.
* Actual block harvesting.
* Drop collection.
* Storage routing.
* Fortune and Silk Touch.
* Mining speed and area upgrades.
* Pause and recovery.

The Quarry should visibly mine with tools that travel, orient, strike, and collect materials.

Never mine outside the selected region. Respect protected blocks, claims, world limits, chunk availability, and server performance.

10. ARTIFICER’S CONTROL LEDGER

Create a unified management tool for:

* Recipe work orders.
* Structure blueprints.
* Quarry configuration.
* Storage networks.
* Machine assignments.
* Inventory priorities.
* Magical anchors.
* Construction progress.

It should simplify large operations without becoming mandatory for ordinary machine use.

11. EXCEPTIONAL ANIMATION STANDARD

Animation is a primary gameplay and presentation feature.

Do not settle for static models with a spinning texture.

Build a reusable animation architecture with:

* Smooth state transitions.
* Procedural animation where appropriate.
* Independent moving parts.
* Natural acceleration and deceleration.
* Mechanical weight.
* Floating motion.
* Rotation and orientation.
* Interaction animation.
* Completion animation.
* Idle animation.
* Multiplayer synchronization.

Every important machine must have meaningful operating animations.

Floating tools must move with intention. They should not teleport or clip through the environment.

Use Book of Dragons as a quality reference for animation transitions and procedural movement.

Use Create as a quality reference for physical mechanical interaction.

12. VFX AND VISUAL FEEDBACK

Develop a reusable visual-effects system.

Include:

* Magical particles.
* Mechanical sparks.
* Material impacts.
* Energy trails.
* Resonance pulses.
* Runic illumination.
* Floating object trails.
* Activation sequences.
* Connection indicators.
* Selection outlines.
* Blueprint previews.
* Quarry region visualization.
* Completion effects.

Use T.O Magic ’n Extras as a reference for the quality and intentionality of magical VFX and cinematic presentation.

Use visual effects sparingly and purposefully. Do not turn every machine into a permanent particle emitter.

Every effect must be:

* Readable.
* Well timed.
* Consistent with the art direction.
* Performance-conscious.
* Configurable.
* Appropriate for multiplayer.

13. SOUND DESIGN

Create a coordinated audio library for machinery, tools, magical interactions, connections, construction, mining, and major activation events.

Use layered sounds, pitch variation, positional audio, and sensible volume falloff.

Do not use the same repetitive sound for every machine.

14. VISUAL OUTLINES AND HIGHLIGHTING

Build shared rendering systems for:

* Quarry selections.
* Blueprint regions.
* Ghost construction previews.
* Machine inspection.
* Magical connections.
* Invalid connections.
* Missing materials.
* Construction progress.
* Selected ore and target blocks.

Use readable edges, restrained transparency, clear corner markers, and distinct states.

Do not modify world blocks simply to create a visual preview.

15. PERFORMANCE AND ACCESSIBILITY

Provide:

* Particle density controls.
* Animation detail controls.
* Reduced-effects mode.
* Distance-based rendering.
* Efficient entity and block rendering.
* Safe chunk-unload handling.
* Configurable visual connections.
* Sensible default settings for lower-end computers.

Never sacrifice core gameplay functionality when effects are disabled.

16. DEVELOPMENT METHOD

Work in the defined phases.

Do not attempt to implement the entire mod in one giant operation.

For every feature:

1. Research.
2. Design.
3. Plan.
4. Model.
5. Texture.
6. Animate.
7. Implement.
8. Compile.
9. Launch.
10. Test.
11. Inspect.
12. Improve.
13. Document.

Maintain version control and working checkpoints.

Create a development gallery of screenshots and recordings.

Do not leave broken placeholders or pretend that a feature is finished because it is registered.

17. ACCEPTANCE CRITERIA

A feature is complete only when:

* It functions in actual gameplay.
* Its assets render correctly.
* Its animations and effects work.
* Its sounds work.
* Its interface is usable.
* Its recipes are accurate.
* JEI displays it correctly.
* Its inventory operations are safe.
* It survives saving and reloading.
* Multiplayer behavior is correct where applicable.
* Its performance is acceptable.
* It fits the mod’s visual identity.

18. IMMEDIATE FIRST TASK

Do not start by generating new content.

First audit the existing project.

Then create:

1. Project audit.
2. Current feature inventory.
3. Design bible.
4. Complete item and block catalog.
5. Machine specifications.
6. Progression and recipe plan.
7. Compatibility architecture.
8. Animation and VFX production plan.
9. Phase implementation schedule.
10. First visual prototype specification.

After presenting the findings, begin with the visual foundation and one exceptionally polished playable machine prototype.

Continue through the phases while maintaining a working, tested project.

Your objective is not to produce the largest number of registrations or the most code.

Your objective is to create a substantial, beautiful, deeply interconnected, exceptionally animated, technically reliable Minecraft mod that players genuinely enjoy using.

Do not give half effort. Use your available tools, research, creativity, and technical abilities to achieve the intended quality.