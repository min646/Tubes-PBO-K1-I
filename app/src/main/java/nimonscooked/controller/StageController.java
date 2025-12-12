package nimonscooked.controller;

import nimonscooked.controller.command.DashCommand;
import nimonscooked.exception.InvalidMoveException;
import nimonscooked.model.Chef;
import nimonscooked.model.Direction;
import nimonscooked.model.Position;
import nimonscooked.model.Stage;
import nimonscooked.model.Tile;
import nimonscooked.model.item.Item;
import nimonscooked.model.station.CuttingStation;
import nimonscooked.model.station.ServingCounter;
import nimonscooked.model.station.Station;
import nimonscooked.model.station.WashingStation;
import nimonscooked.view.AudioManager;
import nimonscooked.view.StageView;

// Controller untuk tangani input chef dan interaksi dengan stage
public class StageController {
    private Stage stage;
    private StageView stageView;

    public StageController(Stage stage, StageView stageView) {
        this.stage = stage;
        this.stageView = stageView;
    }

    // Tangani gerak chef
    public void handleMove(Direction dir) {
        Chef activeChef = stage.getActiveChef();

        // Pause cutting station jika chef meninggalkan tempat
        pauseIfUsingCuttingStation(activeChef);

        // Cek apakah chef terkunci di washing station
        if (isChefStuckWashing(activeChef)) {
            return;
        }

        try {
            activeChef.move(dir, stage.getMap());
            stage.notifyObservers("CHEF_MOVED");
        } catch (InvalidMoveException e) {
            // Tidak bisa bergerak tapi bisa ubah arah
            if (activeChef.getDirection() != dir) {
                activeChef.setDirection(dir);
                stage.notifyObservers("CHEF_DIRECTION_CHANGED");
            }
        }
    }

    // Pause potong jika chef pergi dari cutting station
    private void pauseIfUsingCuttingStation(Chef chef) {
        Position chefPos = chef.getPosition();

        for (Direction dir : Direction.values()) {
            Position adjacentPos = chefPos.getAdjacentPosition(dir);
            Station station = stage.getMap().getStationAt(adjacentPos);

            if (station instanceof CuttingStation) {
                CuttingStation cuttingStation = (CuttingStation) station;
                if (cuttingStation.isCutting() && cuttingStation.getUsingChef() == chef) {
                    cuttingStation.pauseCutting(chef);
                }
            }
        }
    }

    // Cek chef terkunci di washing station (lagi mencuci)
    private boolean isChefStuckWashing(Chef chef) {
        Position chefPos = chef.getPosition();

        for (Direction dir : Direction.values()) {
            Position adjacentPos = chefPos.getAdjacentPosition(dir);
            Station station = stage.getMap().getStationAt(adjacentPos);

            if (station instanceof WashingStation) {
                WashingStation washingStation = (WashingStation) station;
                if (washingStation.isWashing() && washingStation.getUsingChef() == chef) {
                    return true;
                }
            }
        }
        return false;
    }

    // Tangani interaksi chef dengan station atau lantai
    public void handleInteract() {
        Chef activeChef = stage.getActiveChef();
        Position chefPos = activeChef.getPosition();
        Direction dir = activeChef.getDirection();
        Position frontPos = chefPos.getAdjacentPosition(dir);

        Station station = stage.getMap().getStationAt(frontPos);

        if (station != null) {
            // Interaksi dengan station
            if (station.canInteract(activeChef)) {
                if (station instanceof ServingCounter) {
                    ((ServingCounter) station).setStage(stage);
                }
                station.interact(activeChef);
                stage.notifyObservers("INTERACTION");
            }
        } else {
            // Interaksi dengan lantai
            handleTileInteraction(frontPos, activeChef);
        }
    }

    // Tangani interaksi chef dengan item di lantai (ambil/letakkan/tukar)
    private void handleTileInteraction(Position pos, Chef chef) {
        Tile targetTile = stage.getMap().getTile(pos);

        if (targetTile == null || !targetTile.isWalkable()) {
            return;
        }

        boolean chefHasItem = chef.hasItem();
        boolean tileHasItem = targetTile.hasItem();

        // Tukar item antara chef dan lantai
        if (chefHasItem && tileHasItem) {
            Item chefItem = chef.getInventory();
            Item tileItem = targetTile.getItem();

            chef.setInventory(tileItem);
            targetTile.removeItem();
            targetTile.placeItem(chefItem);

            stage.notifyObservers("ITEM_SWAPPED");
        }
        // Letakkan item di lantai
        else if (chefHasItem && !tileHasItem) {
            Item chefItem = chef.getInventory();
            targetTile.placeItem(chefItem);
            chef.setInventory(null);

            stage.notifyObservers("ITEM_DROPPED");
        }
        // Ambil item dari lantai
        else if (!chefHasItem && tileHasItem) {
            Item tileItem = targetTile.getItem();
            chef.setInventory(tileItem);
            targetTile.removeItem();

            stage.notifyObservers("ITEM_PICKED_UP");
        }
    }

    // Shortcut pickup/drop (sama dengan interact)
    public void handlePickupDrop() {
        handleInteract();
    }

    // Ganti chef yang aktif
    public void handleSwitchChef() {
        stage.switchChef();
        stage.notifyObservers("CHEF_SWITCHED");
    }

    // Dash (gerakan cepat) ke arah tertentu
    public void handleDash(Direction dir) {
        Chef activeChef = stage.getActiveChef();

        // Chef terkunci di washing station - tidak bisa dash
        if (isChefStuckWashing(activeChef)) {
            return;
        }

        DashCommand dashCommand = new DashCommand(stage, activeChef, dir);
        dashCommand.execute();

        AudioManager.getInstance().playSFX("dash.wav");
    }

    // Update tampilan stage dengan state terbaru
    public void updateView() {
        stageView.render();
        stageView.updateOrders(stage.getActiveOrders());
        stageView.updateScore(stage.getScore());
        stageView.updateChefInfo(stage.getActiveChef());
    }

    // Tampil overlay game over
    public void showGameOver(nimonscooked.model.StageStatus status) {
        stageView.showGameOver(status);
    }

    // Getter untuk stage view
    public StageView getStageView() {
        return stageView;
    }
}
