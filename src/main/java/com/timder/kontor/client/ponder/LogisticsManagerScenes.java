package com.timder.kontor.client.ponder;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

public class LogisticsManagerScenes {
    public static void network(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("logistics_manager_network", "Connecting a Network");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos deskPos = util.grid().at(2, 1, 2);
        BlockPos seatPos = util.grid().at(2, 1, 3);
        BlockPos linkPos = util.grid().at(1, 1, 2);

        scene.world().showSection(util.select().position(deskPos), Direction.DOWN);
        scene.world().showSection(util.select().position(seatPos), Direction.DOWN);
        scene.idle(10);
        scene.overlay()
                .showText(80)
                .text("The Logistics Manager's Desk allows you to connect a Create Logistics Network to your company.")
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(deskPos))
                .placeNearTarget();
        scene.idle(90);

        ElementLink<EntityElement> villager = scene.world().createEntity(level -> {
            Villager entity = EntityType.VILLAGER.create(level);
            Vec3 pos = util.vector().of(seatPos.getX() + 0.5, seatPos.getY() + 0.5, seatPos.getZ() + 0.5);
            entity.setPos(pos.x, pos.y, pos.z);
            entity.xo = pos.x;
            entity.yo = pos.y;
            entity.zo = pos.z;
            entity.setYRot(180);
            entity.yRotO = 180;
            entity.yHeadRot = 180;
            entity.yHeadRotO = 180;
            return entity;
        });
        scene.idle(10);
        scene.overlay()
                .showText(90)
                .text(
                        "Like every other desk, it has to be staffed with an adult villager. Hiring a logistics manager might require a certain legal level.")
                .attachKeyFrame()
                .pointAt(util.vector().topOf(seatPos))
                .placeNearTarget();
        scene.idle(100);

        scene.world().showSection(util.select().position(linkPos), Direction.EAST);
        scene.idle(10);
        scene.overlay()
                .showText(80)
                .text(
                        "Attaching a Stock Link to the Logistics Manager's Desk will connect the network to your company.")
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(linkPos))
                .placeNearTarget();
        scene.idle(90);

        scene.effects().indicateSuccess(deskPos);
        scene.effects().indicateSuccess(linkPos);
        scene.idle(10);
        scene.overlay()
                .showText(80)
                .text("Once the network is connected, every online company member will receive a chat message.")
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(deskPos))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay()
                .showText(90)
                .text("A company can only be connected to one network and a network can only be used by one company.")
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(linkPos))
                .placeNearTarget();
        scene.idle(100);

        scene.overlay()
                .showControls(util.vector().centerOf(deskPos), Pointing.DOWN, 20)
                .withItem(AllItems.GOGGLES.asStack());
        scene.idle(30);
        scene.overlay()
                .showText(80)
                .text("Use goggles to see the status of the connection.")
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(deskPos))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay()
                .showText(90)
                .text("The Logistics Manager can automatically deliver orders using items from the network.")
                .attachKeyFrame()
                .pointAt(util.vector().centerOf(deskPos))
                .placeNearTarget();
        scene.idle(100);

        scene.overlay()
                .showControls(util.vector().topOf(seatPos), Pointing.DOWN, 20)
                .rightClick();
        scene.overlay()
                .showText(70)
                .text("Configure the automatic order delivery in the UI.")
                .attachKeyFrame()
                .pointAt(util.vector().topOf(seatPos))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay()
                .showText(70)
                .text("If you need more information about connecting logistics networks, ask a consultant.");
        scene.idle(80);
    }
}
