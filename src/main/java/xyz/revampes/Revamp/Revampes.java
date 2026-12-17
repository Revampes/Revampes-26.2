package xyz.revampes.Revamp;

import meteordevelopment.orbit.EventBus;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.IEventBus;
import net.fabricmc.api.ModInitializer;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.revampes.Revamp.commands.CommandManager;
import xyz.revampes.Revamp.config.ConfigManager;
import xyz.revampes.Revamp.events.impl.PreUpdateEvent;
import xyz.revampes.Revamp.events.impl.SettingUpdateEvent;
import xyz.revampes.Revamp.gui.ClickGui;
import xyz.revampes.Revamp.hud.HudManager;
import xyz.revampes.Revamp.hud.HudRenderer;
import xyz.revampes.Revamp.hud.impl.KuudraNotificationsWidget;
import xyz.revampes.Revamp.modules.Module;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.utility.*;
import xyz.revampes.Revamp.utility.kuudra.KuudraListener;
import xyz.revampes.Revamp.utility.skyblock.PartyUtils;

import java.io.File;
import java.io.FileInputStream;
import java.lang.invoke.MethodHandles;
import java.util.function.Supplier;

public class Revampes implements ModInitializer {
	public static final String MOD_ID = "revampes";
	public static Minecraft mc;
	public static final IEventBus EVENT_BUS = new EventBus();
	boolean applied = false;
	public static boolean modulesInitialized = false;

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public ModuleManager moduleManager;
	public CommandManager commandManager;

	public Revampes() {
		moduleManager = new ModuleManager();
		commandManager = new CommandManager();
	}

	@EventHandler
	public void onPreUpdate(PreUpdateEvent e) {
		if (Utils.nullCheck()) {
			for (Module module : ModuleManager.getModules()) {
				if (mc.gui.screen() == null) {
					module.onKeyBind();
				} else if (mc.gui.screen() instanceof ClickGui) {
					module.guiUpdate();
				}
				if (module.isEnabled()) {
					module.onUpdate();
				}
			}
		}
	}

	@EventHandler
	public void onSettingUpdate(SettingUpdateEvent event) {
		ConfigManager.saveConfig();
		ConfigManager.saveServerConfig();
	}

	@Override
	public void onInitialize() {
		mc = Minecraft.getInstance();
		moduleManager.register();
		commandManager.register();
		EVENT_BUS.registerLambdaFactory("xyz.revampes.Revamp", (lookupInMethod, klass) -> (MethodHandles.Lookup) lookupInMethod.invoke(null, klass, MethodHandles.lookup()));
		PartyUtils.init();
		EVENT_BUS.subscribe(this);
		EVENT_BUS.subscribe(new Rotations());
		EVENT_BUS.subscribe(new KuudraListener());
		EVENT_BUS.subscribe(new HudRenderer());
		HudManager.register(new KuudraNotificationsWidget());
		CroesusKeyMappings.register();
		LocationUtils.init();
		ConfigManager.createConfigDir();
	}

	public static void registerCapeTexture(Identifier id, File file) {
		try {
			if (!file.exists() || !file.isFile()) {
				return;
			}

			NativeImage image = NativeImage.read(new FileInputStream(file));
			int srcWidth = image.getWidth();
			int srcHeight = image.getHeight();
			int targetWidth = 64;
			int targetHeight = 32;
			if (srcWidth != targetWidth || srcHeight != targetHeight) {
				int imageWidth = srcWidth;
				int imageHeight = srcHeight;
				while (imageWidth < srcWidth || imageHeight < srcHeight) {
					imageWidth *= 2;
					imageHeight *= 2;
				}
				if (imageWidth < srcWidth * 2) {
					imageWidth = srcWidth;
					imageHeight = srcHeight;
				}
				NativeImage resizedImage = new NativeImage(imageWidth, imageHeight, true);
				for (int x = 0; x < imageWidth; x++) {
					for (int y = 0; y < imageHeight; y++) {
						int srcX = (int) ((float) x / imageWidth * srcWidth);
						int srcY = (int) ((float) y / imageHeight * srcHeight);
						srcX = Math.min(srcX, srcWidth - 1);
						srcY = Math.min(srcY, srcHeight - 1);
						resizedImage.setPixel(x, y, image.getPixel(srcX, srcY));
					}
				}
				image.close();
				image = resizedImage;
			}

			Supplier<String> nameSupplier = id::toString;
			mc.getTextureManager().registerAndLoad(id, new SimpleTexture(id));
		} catch (Exception e) {
		}
	}
}
