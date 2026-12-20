package de.blitzi.blitziessentials.fx;

import java.util.function.IntConsumer;

/** Ruft jeden Tick eine Funktion auf (z. B. um über Zeit Partikel zu erzeugen). Zeichnet selbst nichts. */
public class FxEmitter implements Fx {
    private final int duration;
    private final IntConsumer onTick;
    private int age;

    public FxEmitter(int durationTicks, IntConsumer onTick) {
        this.duration = durationTicks;
        this.onTick = onTick;
    }

    @Override
    public boolean tick() {
        onTick.accept(age);
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
    }
}
