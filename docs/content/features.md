---
title: "Features"
---

This page contains details for all the features that are currently in the mod.

If you have any questions about original game functions,
please search on the [Minecraft wiki] first before asking for help.
If you have any suggestions on improvements to existing features or about a new feature,
you can [join the discord server][discord] or [post an issue][issues].

There is also a page for [viewing all sound effects][sounds] used in this mod.

## Camera Controls

Like most 3D games, you can rotate the camera 360 degrees freely in Minecraft with the mouse,
and the direction you look is the direction to go forward while you press the W key.
This feature allows you to control the camera (your in-game facing direction and crosshair) through the keyboard.
The mod will automatically report the current direction as the camera moves,
such as `North`, `South East`, `Up`, `Down`, and `Straight`.

See also: [Keybindings]({{% relref "/keybindings#camera-controls" %}}),
[Configuration]({{% relref "/config#camera-controls" %}})

## Mouse Simulation

This feature allows you to simulate five mouse operations (left middle right click, scroll up and down) through the
keyboard, while the original mouse input still works.
This feature supports continuous key pressing,
e.g., destroying a block requires continuous pressing of the left mouse button against that block.

You MUST keep the vanilla `Attack/Destroy` key, `Use Item/Place Block`
key and `Pick Block` key set to the default mouse keys.
This feature will only simulate mouse operations,
not directly execute the attack or place operation; it needs the mouse key bindings as a medium.

See also: [Keybindings]({{% relref "/keybindings#mouse-simulation" %}}),
[Configuration]({{% relref "/config#mouse-simulation" %}})

## Read Crosshair

This mod will automatically speak the information of the block and entity
(i.e., living creatures and moving objects) you’re targeting with your crosshair
(i.e., what you're looking at).
The crosshair is in the center of the screen.

If you're looking at a block, the mod will speak which side of that block you’re looking at;
this is useful for recognizing directions and placing blocks accurately.
For example, if the mod says `Stone North`, it means you're looking at the north side of a stone block;
this indicates that you’re within 180 degrees of where this side is facing, not necessarily directly in front of it.
You can determine your current location with the help of your relative position to the static block.

For simple targets, the mod will only speak the name (and side if it's a block),
such as `Pig`, `Cow`, `Grass Block Up`, `Stone North`.
For functional blocks or entities with multiple forms, the mod will also speak current state of the block,
such as `Ripe Wheat Crops Up`, `White Sheep Shearable`, `Opened Oak Door South`, `Powered Dispenser West Facing East`.

See also: [Configuration]({{% relref "/config#read-crosshair" %}})

### Relative Position Sound Cue

Whenever you're looking at a block or entity,
the mod will play a piano sound cue to indicate the relative location between you and the target.
Volume to represent distance, the louder the sound, the closer the distance.
Pitch to represent elevation, the higher the sound, the higher the target relative to you.
You can turn off this feature or change the sound volume in config.

See also: [Configuration]({{% relref "/config#relative-position-sound-cue" %}})

### Partial Speaking

Make the mod only (or only not) speak entities/blocks that you've configured.
This feature can be easily misused, so it is not enabled by default.
This works as a whitelist or a blacklist depending on how you choose to set it up.
For example,
you can disable the announcement of grass blocks from the narration
by setting the mode to blacklist and adding grass as a phrase.

See also: [Configuration]({{% relref "/config#partial-speaking" %}})

## Points of Interest

This feature will scan and notify (with sound cues) you of (pre-configured) special blocks and all types of entities
around you. You can listen to the sound cues for different types of blocks and entities on the Sound Demo page.

What blocks are considered special? Those you tend to miss.
In Minecraft, not every block is cube-shaped — for example, buttons are tiny squares, glass panes are thin bars,
ladders are a thin layer attached to another block, you'll find it difficult to point precisely at these blocks.
Precious blocks like raw ores can be seen at a glance by sighted players,
but visually impaired players will need to point at them to know their existence.

By the same logic, entities (players, animals, monsters) are movable,
so scanning and locking onto them helps you get close to and interact with them.
Be aware that if you keep any menu screen open,
the mod will stop scanning and notifying you of entities for a cleaner screen narration,
which may get you in danger if there are monsters around you.

See also: [Configuration]({{% relref "/config#point-of-interest" %}}),
[Keybindings]({{% relref "/keybindings#point-of-interest" %}})

### Object Tracker

The object tracker allows you to get an idea of your surroundings by listing all POI blocks and entities near you,
allowing you to hear where they are and lock onto any of them.

All special blocks and entities (objects) are grouped in the following groups:
- Entities
    - Your pets
    - Other pets
    - Bosses
    - Hostile mobs
    - Passive mobs
    - Players
    - Vehicles
    - Items
- Blocks
    - Ores
    - Doors
    - Fluids
    - Functional blocks
    - Blocks with interface

There is one other group that's special called other blocks.
In this group, one of every block type surrounding you will be listed.
This can be useful when trying to find something specific that isn't in the groups above.

### POI Locking

You can lock onto the object currently being targeted by the object tracker with a key,
then your camera will follow the target as it moves, so you can approach it more easily.
For example, when you want to mine an ore, capture an animal or fight a monster.

Note that:

* The mod will continue locking on the position where the eye of ender disappears
  (if you enabled `Auto Lock on to Eye of Ender when Used` in the config).
* The mod will automatically stop locking on ladders when you start climbing them,
  so you can directly climb the ladder without manually pressing the unlock key.
* The mod will automatically stop locking on blocks if they are destroyed or changed
  (for example, a [door] is opened or closed, or a [piston] is activated).

#### Bow aim assist

When you start drawing the bow, you will automatically lock onto the nearest hostile mob.
A sound will play indicating if you can hit your target and how far the bow has been drawn.
If the sound playing is a piano, you can shoot the target, and if it's a bass, you can't shoot the target.
The sound will increase in pitch 3 times as you draw the bow, stopping when the bow is fully drawn.

See also: [Configuration]({{% relref "/config#entitiesblocks-locking" %}}),
[Keybindings]({{% relref "/keybindings#point-of-interest" %}})

### POI Marking

Sometimes you may need to search for a special type of block that is not in the pre-configured list.
You can mark the type while it is selected in the object tracker.
You can set the mod to only scan and notify for marked types
or suppress scanning and notifying for pre-configured types.

Additionally, when a block is marked,
a new group will appear at the top of the object tracker containing all blocks of that type nearby.

See also: [Configuration]({{% relref "/config#entitiesblocks-marking" %}}),
[Keybindings]({{% relref "/keybindings#point-of-interest" %}})

## Fall Detector

This feature will alert you with a foot stomping sound cue when you're near the edge of a big drop.
It will play a sound effect for every location that meets the set threshold distance, the louder the sound,
the closer you are to the edge.

See also: [Configuration]({{% relref "/config#fall-detector" %}})

## Access Menu

This menu can be accessed by pressing the F4 key by default
and integrates a number of helper functions which can be executed from within the menu
or by using the individual hotkey directly.
Note that the individual function keys aren't bound by default, aside from narrate target,
so you will need to bind the ones you want to use yourself.

| Function                              | Description                                                                                                                                        |
|---------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| 1. Block and fluid target information | Speak the name and information of the targeted block, the range (20 blocks) is much more than the `Read Crosshair` triggering distance. |
| 2. Block and fluid target position    | Speak the x y z position of the targeted block                                                                                                     |
| 3. Light level                        | Speak the [light] level of the player's position                                                                                                   |
| 4. Find Closest Water Source          | Find the closest [water] source block in the set range, play a [Item plops] bubbling sound at target position                                      |
| 5. Find Closest Lava Source           | Find the closest [lava] source block in the set range,  play a [Item plops] bubbling sound at target position                                      |
| 6. Biome                              | Speak the name of the [biome] that the player is currently in                                                                                      |
| 7. Time of Day                        | Speak the current time of the in-game [Daylight Cycle]                                                                                             |
| 8. XP                                 | Speak the player's current [experience] level and progress                                                                                         |
| 9. Refresh screen Reader              | Refresh the screen Reader                                                                                                                          |
| 0. Open Config Menu                   | Opens the Config Menu which can be used to change the configs of this mod that take effect immediately                                             |

See also: [Configuration]({{% relref "/config#access-menu" %}}),
[Keybindings]({{% relref "/keybindings#access-menu" %}})

## Player Condition

Some features that help you understand the status of the character you control.

### Position Narrator

Minecraft has a built-in [absolute coordinate system][coordinates], x-axis for the longitude, z for the latitude,
and y for the elevation. This feature provides keystrokes to read out both absolute and chunk-relative coordinates
(your 0-15 position within the current chunk section).

See also: [Keybindings]({{% relref "/keybindings#position-narrator" %}})

### Player Status

This feature adds a key to speak your current status,
which includes things like health, hunger, armor, air remaining (if in water), etc.
The mod will automatically speak gaining and losing effects.

See also: [Configuration]({{% relref "/config#player-warnings" %}}),
[Keybindings]({{% relref "/keybindings#speak-player-status" %}})

### Player Warnings

This feature warns you using a metal sound when your [air] (only tracked when you're submerged in water),
[health], or [hunger] fall below the set thresholds.
You'll hear something like `Warning, Health is {current health}`.
If you enable the `Play Sound` config, you'll also hear a sound cue along with the warning words.
You may also want to learn about [the various damage types][damage] in the game.

#### Durability Warnings
This feature warns you when the durability value of your held items or worn armor reaches set thresholds.

See also: [Configuration]({{% relref "/config#player-warnings" %}})

## Speak Text Editing

The mod will simulate the feedback you get when typing text in other software's input boxes.
It will speak the text that you delete, select, cursor over on the [Chat Screen][chat],
[Command Block Screen], and so on.
The mod also simplifies the original [command] suggestion narration for a better typing experience with lesser annoying
too-detailed narrations.
The content of one command suggestion narration will be like
`{the order of focused suggestion}x{total number of suggestions} {suggestion} selected`,
the format can be customized in the config.

See also: [Configuration]({{% relref "/config#general" %}})

## Other Small Features

Some small features that are automatically triggered based on your actions.

See also: [Configuration]({{% relref "/config#general" %}})

### Speak Held Item

When you switch held items, speak the name and number of items in your hand (main hand only).
If you feel that continuous item count reporting is annoying,
you can disable it in the [configuration]({{% relref "/config#features" %}}).

### Biome Indicator

Speak the name of the [biome] when you enter one.

### XP Indicator

Speak when your [experience] level is increased or decreased.

### Speak Picked Up Items While Holding Fishing Rod

This feature will speak the items that you pick up while you're holding a fishing rod,
even if you're not actually fishing.

### Speak Chat Messages

Speak [chat] messages, so you won't miss your friends' conversation.
If you feel that too many chat messages are too noisy,
you can turn off showing chat messages in the original `Chat Settings...` options,
or press `P`
to open the [Social Interactions Screen] to mute particular players.

See also: [Keybindings]({{% relref "/keybindings#speak-chat-messages" %}})

### Play a sound for new chat messages

By default, the mod | will play a sound when sending or recieving a message in chat.
The volume of this is controlled by the UI sounds slider in the game settings.

### Speak Action Bar Messages

Messages shown in the form of the [action bar] are common in modded multiplayer servers,
usually they are used as server announcements or for showing mod-specific information,
for example, in hypixel it shows extra `health, defense, mana` values of players.
When you feel like the mod is repeating action bar messages,
that's because the messages are partially updated but the mod will speak the whole sentence,
try enabling the `Only Speak Action Bar Updates` config in the
[configuration]({{% relref "/config#features" %}})
and find what you like the most.

### I18N Fallback Mechanism

Minecraft has support for many languages, when referring to languages that this mod supports,
we mean text that is introduced by this mod and doesn't exist in the original game.
This mod has a fallback mechanism for I18n in case it fails on unsupported languages or text that is not currently
translated in supported languages.
If any text is not translated to your language in I18N yet, the mod will use the English version instead.
Setting the game to your familiar language is recommended, even if it's not supported by this mod,
since you can still benefit from the translation of the game's original text, such as the names of blocks or entities.

[Minecraft wiki]: https://minecraft.wiki/?search
[discord]: https://discord.mcaccess.org/
[issues]: https://github.com/minecraft-access/minecraft-access/issues
[sounds]: {{% relref "/sounds" %}}
[door]: https://minecraft.wiki/w/Door
[piston]: https://minecraft.wiki/w/Piston
[light]: https://minecraft.wiki/w/Light
[water]: https://minecraft.wiki/w/Water
[Item plops]: https://minecraft.wiki/w/Item_(entity)#Sounds
[lava]: https://minecraft.wiki/w/Lava
[biome]: https://minecraft.wiki/w/Biome
[Daylight Cycle]: https://minecraft.wiki/w/Daylight_cycle
[experience]: https://minecraft.wiki/w/Experience
[coordinates]: https://minecraft.wiki/w/Coordinates
[air]: https://minecraft.wiki/w/Damage#Drowning
[health]: https://minecraft.wiki/w/Health
[hunger]: https://minecraft.wiki/w/Hunger
[damage]: https://minecraft.wiki/w/Damage
[chat]: https://minecraft.wiki/w/Chat
[Command Block Screen]: https://minecraft.wiki/w/Command_Block#Modification
[command]: https://minecraft.wiki/w/Commands
[Social Interactions Screen]: https://minecraft.wiki/w/Social_interactions
[action bar]: https://minecraft.wiki/w/Commands/title
