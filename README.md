# NIMONSCOOKED

Repository ini dibuat untuk memenuhi Tugas Besar IF2010 Pemrograman Berorientasi Objek 2025/2026  
Proyek ini menggunakan Gradle sebagai builder dan JavaFX untuk membuat antarmuka game.

![nimong](https://github.com/min646/tubes-PBO-K1-I/blob/main/app/src/main/resources/ui/backgrounds/nimong.png)

## Kompilasi

1) Buka terminal di root repo ini.  
2) Bersihkan dan kompilasi  

./gradlew.bat clean build -x test  


## Menjalankan

Jalankan aplikasi dengan Gradle

./gradlew.bat run

## Member List

| Nama                      |   NIM    |  Pembagian kerja  |
| ------------------------- | :------: | ------------------|
| Muhammad Okto Huzzainy    | 18224021 | Station.java, CuttingStation.java, CookingStation.java, AssemblyStation.java, WashingStation.java, ServingCounter.java, IngredientStorage.java, PlateStorage.java, TrashStation.java, CookingDevice.java, Oven.java |
| Mineva Azzahra            | 18224029 | GameController.java, StageController.java, MenuController.java, InputHandler.java, GameView.java, StageView.java, MenuView.java, HowToPlayView.java, StageSelectView.java, SpriteManager.java, AudioManager.java, FontManager.java |
| Muthia Ariesta Anggraeni  | 18224045 | Item.java, Ingredient.java, Dish.java, Plate.java, KitchenUtensil.java, Preparable.java, IngredientType.java, IngredientState.java, Recipe.java, RecipeComponent.java, RecipeManager.java, Order.java |
| Haidarrozan Pramasony     | 18224103 | Game.java, Stage.java, Map.java, Tile.java, TileType.java, Chef.java, ChefAction.java, Position.java, Direction.java, StageStatus.java, StageResult.java |

## Direktori Singkat

app/  
├── src/main/java/nimonscooked/  
├── src/main/resources/  
└── build.gradle  
