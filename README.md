# CS 67 Final

Dev Team: Alvin Dong, Dan Murlaga

This game was developed for our final project.

# Features

 - Saving and Loading
 - Persistent Data (player name)
 - (Massive) Skill Tree
 - Procedural Choice Generation

# Notable Parts of the Codebase

**Entity**
 - Player
 - Enemy

**RoomData**
 - CombatData
   - EliteData
   - BossData
 - ShopData

**CombatReward** (interface)
 - ItemReward
 - MoneyReward
 - SkillReward
 - StatReward

**Screen** (interface from LibGDX)
 - BaseScreen
   - LoadingScreen
   - UIScreen
     - MainMenu
     - Room
       - ShopRoom
       - CombatRoom

**SkillDatabase** (graph data structure)

**RunState** (main data storage class)