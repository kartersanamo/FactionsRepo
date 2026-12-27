package com.kartersanamo.faction.commands.faction.claim;

import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import com.kartersanamo.faction.commands.FactionSubCommand;
import com.kartersanamo.faction.model.ChunkClaim;
import com.kartersanamo.faction.model.Faction;
import com.kartersanamo.faction.model.FactionResult;
import com.kartersanamo.faction.systems.FactionSystem;
import org.bukkit.entity.Player;

public class UnclaimSubCommand extends FactionSubCommand {

    public UnclaimSubCommand(FactionSystem factionSystem) {
        super(factionSystem);
    }

    @Subcommand("unclaim")
    public void onUnclaimCommand(Player player, @Optional Integer radius) {
        if (radius == null || radius == 1) {
            performUnclaim(ChunkClaim.from(player.getLocation()), player);
            return;
        }

        if (radius <= 0) {
            msg(player, "claim.unclaim-radius-zero");
            return;
        }

        radius = radius - 1; // center chunk is included in the radius loop
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                ChunkClaim claim = ChunkClaim.from(player.getLocation().add(x * 16, 0, z * 16));
                performUnclaim(claim, player);
            }
        }
    }

    private void performUnclaim(ChunkClaim claim, Player player) {
        FactionResult result = factionSystem.unclaimChunk(player, claim);
        switch (result) {
            case SUCCESS:
                msg(player, "claim.unclaim-success", "chunk", claim.getX(), "chunkz", claim.getZ());
                break;
            case NOT_IN_FACTION:
                msg(player, "general.not-in-faction");
                break;
            case NO_PERMISSION:
                msg(player, "general.no-permission");
                break;
            case NOT_CLAIMED:
                msg(player, "claim.unclaim-none");
                break;
            case OTHER_CLAIM:
                Faction owner = factionSystem.getFactionAt(claim);
                msg(player, "claim.unclaim-other", "faction", owner != null ? owner.getName() : "?");
                break;
            case CORE_PLACED:
                msg(player, "claim.unclaim-core");
                break;
            default:
                msg(player, "claim.unclaim-failed");
                break;
        }
    }
}
