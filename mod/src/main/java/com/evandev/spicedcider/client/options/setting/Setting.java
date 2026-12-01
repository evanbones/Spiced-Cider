package com.evandev.spicedcider.client.options.setting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface Setting {

    Component name();

    default List<FormattedCharSequence> tooltip() {
        return List.of();
    }

    @Nullable
    default Impact impact() {
        return null;
    }

    boolean isDefault();

    boolean canReset();

    void reset();

    default boolean isActive() {
        return true;
    }

    AbstractWidget createWidget(int width);

    default void beforeRender(AbstractWidget widget) {
    }

    default void afterRelease() {
    }

    default Setting unavailable(Component reason) {
        Setting base = this;
        return new Setting() {
            @Override
            public Component name() {
                return base.name();
            }

            @Override
            public List<FormattedCharSequence> tooltip() {
                return Minecraft.getInstance().font.split(reason, 200);
            }

            @Override
            public Impact impact() {
                return base.impact();
            }

            @Override
            public boolean isDefault() {
                return true;
            }

            @Override
            public boolean canReset() {
                return false;
            }

            @Override
            public void reset() {
            }

            @Override
            public boolean isActive() {
                return false;
            }

            @Override
            public AbstractWidget createWidget(int width) {
                return base.createWidget(width);
            }
        };
    }

    default Setting named(Component name) {
        Setting base = this;
        return new Setting() {
            @Override
            public Component name() {
                return name;
            }

            @Override
            public List<FormattedCharSequence> tooltip() {
                return base.tooltip();
            }

            @Override
            public Impact impact() {
                return base.impact();
            }

            @Override
            public boolean isDefault() {
                return base.isDefault();
            }

            @Override
            public boolean canReset() {
                return base.canReset();
            }

            @Override
            public void reset() {
                base.reset();
            }

            @Override
            public boolean isActive() {
                return base.isActive();
            }

            @Override
            public AbstractWidget createWidget(int width) {
                return base.createWidget(width);
            }

            @Override
            public void beforeRender(AbstractWidget widget) {
                base.beforeRender(widget);
            }

            @Override
            public void afterRelease() {
                base.afterRelease();
            }
        };
    }
}
