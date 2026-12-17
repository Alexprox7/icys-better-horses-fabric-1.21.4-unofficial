package icy.betterhorses.net.mixin;

import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.client.HccThrottle;
import icy.betterhorses.net.client.HorseAutodriveController;
import icy.betterhorses.net.client.HorseGearController;
import icy.betterhorses.net.client.HorseFreeLookController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {

    @Inject(method = "tick()V", at = @At("TAIL")) // 1.21.4 port: tick() lost its parameters
    private void bh_applyHorseAutodrive(CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        Screen screen = client.screen;

        boolean mounted = false;
        int horseId = 0;
        long tick = 0L;
        AbstractHorse riddenHorse = null;

        if (client.level != null && player != null) {
            Entity vehicle = player.getControlledVehicle();
            if (vehicle instanceof AbstractHorse horse && BhHorseKind.managed(horse)
                    && horse.getControllingPassenger() == player) {
                mounted = true;
                horseId = horse.getId();
                riddenHorse = horse;
                tick = client.level.getGameTime();
            }
        }
        boolean eligible = mounted && screen == null;

        HorseFreeLookController.INSTANCE.tick(eligible ? riddenHorse : null);

        HorseAutodriveController.Output output = HorseAutodriveController.INSTANCE.tick(
                tick,
                mounted,
                horseId,
                this.keyPresses.forward(), // 1.21.4 port: up/down/left/right -> keyPresses record
                this.keyPresses.backward(),
                this.keyPresses.left(),
                this.keyPresses.right(),
                this.forwardImpulse,
                this.leftImpulse
        );

        boolean held = this.keyPresses.forward();
        boolean forwardDown = output.forwardDown();
        float forwardImpulse = output.forwardImpulse();
        float leftImpulse = output.leftImpulse();
        boolean geared = false;
        if (output.active()) {
            HorseGearController.INSTANCE.reset();
        } else if (HorseGearController.INSTANCE
                .tick(mounted, riddenHorse, this.keyPresses.forward(), this.keyPresses.backward())
                .geared()) {
            geared = true;
            forwardDown = true;
            forwardImpulse = 1.0F;
        }
        HccThrottle.tick(riddenHorse, output.active() || geared, held);
        HorseGearController.INSTANCE.driving(output.active() || geared ? forwardImpulse : Float.NaN);

        net.minecraft.world.entity.player.Input keys = this.keyPresses;
        this.keyPresses = new net.minecraft.world.entity.player.Input(forwardDown, output.backDown(),
                output.leftDown(), output.rightDown(), keys.jump(), keys.shift(), keys.sprint());
        this.leftImpulse = leftImpulse;
        this.forwardImpulse = forwardImpulse;
    }
}
