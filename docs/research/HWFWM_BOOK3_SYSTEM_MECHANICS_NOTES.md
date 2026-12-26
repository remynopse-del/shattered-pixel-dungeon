# HWFWM Book Three — verified System and mechanics observations

Status: targeted primary-source review of an author-authorised Book Three PDF recovered from Gmail on 26 December 2026. References below use PDF page numbers (1-based). This is a partial, targeted review, not a claim that all 726 pages or all chapters have been audited.

## Character status and ability panels

### Jason Asano — PDF p. 122

The status panel records:
- Four attributes, each associated with an Essence and its own Iron subrank.
- Four Essence slots filled.
- Four Essence groups, each displayed with a five-of-five ability count.
- Twenty individually named abilities across the four Essences.
- Each ability has its own displayed classification, rank sublevel and progress percentage.

This is a character-specific snapshot. It confirms that ability progress is recorded individually rather than as one shared percentage for every ability. Do not use Jason's exact Essence/ability combination as a generic player starting build.

## Ability advancement and attribute gates

### Midnight Eyes — PDF pp. 128–129

The System notification records Midnight Eyes reaching Iron 9 (100%) and then Bronze 0 (00%), with a new effect at the new rank. The ability panel lists no base cost and no cooldown; its Iron effect is dark vision and its Bronze effect is magic sensing. Its panel explicitly blocks further advancement until all four attributes reach Bronze.

Implementation implications:
- A rank transition can carry a newly revealed rank-specific effect.
- An ability can have an ability-specific advancement gate tied to all four attributes.
- The gate belongs to this ability's source record; it must not be copied to all abilities.
- The character's ability progression is not the same field as the four attribute tracks.

## Magical saturation versus magical density

### Astral-space explanation — PDF pp. 297–299

The System reports entry into a zone of high magical saturation and an increased rate of magical manifestations. The characters then distinguish two separate environmental variables:

- **Magical saturation:** quantity of ambient magic; affects how many monsters, Essences and Awakening Stones manifest. A monster surge is a temporary increase in saturation.
- **Magical density:** quality of ambient magic; affects the rank of monsters that manifest and other magical behaviour, including which rituals can be performed and whether certain magic items function.
- The example explains that an Iron-rank monster naturally breaks back down into magic after about a month. Treat this as the stated Iron-rank example, not as a proven universal despawn timer for every creature/rank.
- A regional shorthand such as "mid-Iron" describes the most common monster rank in that environment, not a character level or an exact numeric density value.

This distinction should become two separate world-environment parameters in the game simulation. Do not collapse spawn frequency and monster power/rank into one difficulty scalar.

### Encounter ecology — PDF pp. 312–314

The team observes that high saturation can produce more frequent encounters and that weaker monster types can occur in larger numbers. The example contrasts a pair of Bronze monsters with a larger group of normally solitary Iron bark lurkers. It also shows the party adapting its encounter policy: initially face unfamiliar threats together, then assign members to encounters they are best equipped to handle or learn from.

This supports density/saturation-driven encounter ecology as a source-backed design direction, but does not provide a universal spawn table, exact encounter interval, or numeric group-size formula.

## Attribute effects and combat capability

### Bronze-rank adjustment — PDF pp. 485–486

The narrative describes a significant capability transition when the team's attributes advance from Iron to Bronze. It associates:
- Power with strength.
- Speed with agility, flexibility, dexterity, coordination and proprioception.
- Spirit with faster thought, improved situational awareness and spatial perception.

The text also stresses adaptation and training: raw attribute changes are not equivalent to instantly mastering all resulting movement and combat techniques. Treat these as qualitative, rank-transition observations, not a complete stat-to-formula specification.

## Ability-panel example: Power Thief

### PDF p. 633

The panel records Power Thief as a special attack with boon, affliction and magic classifications; very high mana cost; five-minute cooldown; and a current state of Bronze 3 (32%). It distinguishes an Iron-rank effect from a Bronze-rank improvement. The Iron effect steals a random active-use ability temporarily and constrains use to the thief's rank; the Bronze effect permits selecting a target ability, with a random fallback if the target lacks it.

Record this as an individual ability example. The cited panel does not, by itself, establish a universal ability-stealing rule or identify a reusable player Essence mapping. Keep its classifications, cost, cooldown, rank state and effects attached to this ability record only.

## Rank disparity and encounter outcomes

### PDF pp. 698–699

A Bronze-rank character's attack against a Silver-rank monster demonstrates that rank disparity is a significant defensive factor, but not an absolute guarantee of immunity. The scene attributes the unusual result to a combination of circumstances and abilities, including an ability that negates rank-disparity damage reduction and damage of a higher category. The monster survives the initial strike.

This is an example of interacting exceptions and tactical context. Do not implement a simple rule that lower-rank characters can never harm higher-rank monsters, or assume the example's outcome is typical.

## Implementation boundaries

1. Keep saturation and density as separate world-state variables.
2. Use density to influence the rank distribution of manifestations; use saturation to influence manifestation frequency/quantity. Numeric curves remain undefined until more primary-source evidence is catalogued.
3. Store ability rank, subrank, progress, costs, cooldowns, classifications and rank effects per ability.
4. Store ability-specific attribute gates as data; do not generalise Midnight Eyes' gate.
5. Keep attribute rank advancement separate from ability advancement.
6. Do not derive XP, kill rewards, spawn rates, universal timers or rank-damage formulas from these passages.
7. Keep all book-derived entries as source-linked research records. A verified book record can be primary for rules design, but executable game effects still require an explicit implementation decision and tests.

## Source traceability

- HWFWM Book Three, PDF pp. 122–123: Jason's status panel and individually tracked ability progress.
- HWFWM Book Three, PDF pp. 128–129: Midnight Eyes rank transition, rank-specific effects and ability-specific attribute gate.
- HWFWM Book Three, PDF pp. 297–299: high magical saturation notification; saturation/density distinction; monster manifestation and environmental effects.
- HWFWM Book Three, PDF pp. 312–314: encounter frequency/group examples and training context.
- HWFWM Book Three, PDF pp. 485–486: qualitative attribute effects and adaptation to Bronze.
- HWFWM Book Three, PDF p. 633: Power Thief ability panel.
- HWFWM Book Three, PDF pp. 698–699: rank-disparity interaction example.
