package xyz.revampes.Revamp.modules.impl.other;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import xyz.revampes.Revamp.events.impl.ReceiveMessageEvent;
import xyz.revampes.Revamp.modules.Module;
import xyz.revampes.Revamp.settings.impl.ButtonSetting;
import xyz.revampes.Revamp.settings.impl.SliderSetting;
import xyz.revampes.Revamp.utility.LocationUtils;
import xyz.revampes.Revamp.utility.ServerUtils;
import xyz.revampes.Revamp.utility.skyblock.PartyUtils;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Responds to Odin-style !commands received through supported Minecraft chat channels. */
public class ChatCommands extends Module {
    private static final Pattern CHAT = Pattern.compile("^(?:Party > (?:\\[[^]]*])? ?(\\w{1,16}): ?(.+)|Guild > (?:\\[[^]]*])? ?(\\w{1,16}): ?(.+)|From (?:\\[[^]]*])? ?(\\w{1,16}): ?(.+)|Co-op > (?:\\[[^]]*])? ?(\\w{1,16}): ?(.+))$");
    private final ButtonSetting party = new ButtonSetting("Party Commands", true);
    private final ButtonSetting guild = new ButtonSetting("Guild Commands", false);
    private final ButtonSetting privateMessages = new ButtonSetting("Private Commands", true);
    private final ButtonSetting coop = new ButtonSetting("Co-op Commands", true);
    private final SliderSetting delay = new SliderSetting("Response Delay (ticks)", 6, 0, 20, 1);
    private final Map<String, ButtonSetting> commands = new java.util.LinkedHashMap<>();
    private int pendingTicks;
    private Runnable pending;

    public ChatCommands() {
        super("Chat Commands", category.Other);
        registerSetting(party); registerSetting(guild); registerSetting(privateMessages); registerSetting(coop);
        registerSetting(delay);
        for (String name : new String[]{"Help", "Coords", "Odin", "Boop", "Kick", "Coinflip", "Eightball", "Dice", "Warp", "Allinvite", "Transfer", "Promote", "Demote", "Ping", "TPS", "FPS", "Time", "Location", "Holding", "Invite", "Queue Instance"}) {
            ButtonSetting setting = new ButtonSetting(name, true);
            commands.put(name.toLowerCase(), setting);
            registerSetting(setting);
        }
    }

    @Override public String getDesc() { return "Adds chat commands such as !coords, !boop, !dice and party controls."; }

    @EventHandler
    public void onChat(ReceiveMessageEvent event) {
        String text = event.getMessage().getString().replaceAll("§.", "").trim();
        Matcher match = CHAT.matcher(text);
        if (!match.matches()) return;
        String channel;
        String sender;
        String message;
        if (match.group(1) != null) { channel="party"; sender=match.group(1); message=match.group(2); if (!party.isToggled()) return; }
        else if (match.group(3) != null) { channel="guild"; sender=match.group(3); message=match.group(4); if (!guild.isToggled()) return; }
        else if (match.group(5) != null) { channel="private"; sender=match.group(5); message=match.group(6); if (!privateMessages.isToggled()) return; }
        else { channel="coop"; sender=match.group(7); message=match.group(8); if (!coop.isToggled()) return; }
        if (!message.startsWith("!") || message.length() < 2) return;
        String[] parts = message.substring(1).trim().split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String arg = parts.length > 1 ? parts[1] : "";
        pending = () -> execute(channel, sender, command, arg);
        pendingTicks = Math.max(0, (int) delay.getInput());
    }

    @Override
    public void onUpdate() {
        if (pending == null) return;
        if (pendingTicks-- > 0) return;
        Runnable task = pending; pending = null; task.run();
    }

    private void execute(String channel, String sender, String command, String arg) {
        if (mc.player == null || mc.getConnection() == null) return;
        switch (command) {
            case "help", "h" -> reply(channel, sender, "Commands: !" + String.join(", !", commands.entrySet().stream().filter(e -> e.getValue().isToggled()).map(Map.Entry::getKey).toList()));
            case "coords", "co" -> { if (enabled("coords")) reply(channel, sender, String.format("x: %.1f, y: %.1f, z: %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ())); }
            case "odin", "od" -> { if (enabled("odin")) reply(channel, sender, "Odin! https://discord.gg/2nCbC9hkxT"); }
            case "boop" -> { if (enabled("boop") && validName(arg)) mc.getConnection().sendCommand("boop " + arg.trim()); }
            case "cf" -> { if (enabled("coinflip")) reply(channel, sender, Math.random() < .5 ? "heads" : "tails"); }
            case "8ball" -> { if (enabled("eightball")) reply(channel, sender, new String[]{"It is certain", "Without a doubt", "Yes definitely", "Most likely", "Reply hazy try again", "Ask again later", "Don't count on it", "My reply is no", "Outlook not so good", "Very doubtful"}[(int)(Math.random()*10)]); }
            case "dice" -> { if (enabled("dice")) reply(channel, sender, Integer.toString(1 + (int)(Math.random()*6))); }
            case "warp", "w" -> { if (isPartyLeader(channel) && enabled("warp")) mc.getConnection().sendCommand("party warp"); }
            case "allinvite", "allinv" -> { if (isPartyLeader(channel) && enabled("allinvite")) mc.getConnection().sendCommand("party settings allinvite"); }
            case "pt", "ptme", "transfer" -> { if (isPartyLeader(channel) && enabled("transfer")) mc.getConnection().sendCommand("party transfer " + resolve(arg, sender)); }
            case "promote" -> { if (isPartyLeader(channel) && enabled("promote")) mc.getConnection().sendCommand("party promote " + resolve(arg, sender)); }
            case "demote" -> { if (isPartyLeader(channel) && enabled("demote")) mc.getConnection().sendCommand("party demote " + resolve(arg, sender)); }
            case "kick", "k" -> { if (isPartyLeader(channel) && enabled("kick")) mc.getConnection().sendCommand("party kick " + resolve(arg, sender)); }
            case "ping" -> { if (enabled("ping")) reply(channel, sender, "Current Ping: " + ServerUtils.getAveragePing().toMillis() + "ms"); }
            case "tps" -> { if (enabled("tps")) reply(channel, sender, String.format("Current TPS: %.1f", ServerUtils.getAverageTps())); }
            case "fps" -> { if (enabled("fps")) reply(channel, sender, "Current FPS: " + mc.getFps()); }
            case "time" -> { if (enabled("time")) reply(channel, sender, "Current Time: " + ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z"))); }
            case "location" -> { if (enabled("location")) reply(channel, sender, "Current Location: " + LocationUtils.getCurrentArea()); }
            case "holding" -> { if (enabled("holding")) reply(channel, sender, "Holding: " + mc.player.getMainHandItem().getHoverName().getString()); }
            case "invite", "inv" -> {
                if (channel.equals("private") && enabled("invite")) {
                    mc.player.sendSystemMessage(Component.literal("§aClick to invite " + sender).withStyle(style -> style
                            .withClickEvent(new ClickEvent.RunCommand("/party invite " + sender))
                            .withHoverEvent(new HoverEvent.ShowText(Component.literal("Invite " + sender + " to your party")))));
                }
            }
            case "m?", "f?", "t?" -> {
                if (channel.equals("party") && PartyUtils.isLeader() && enabled("queue instance")) {
                    String floor = arg.isBlank() ? (command.equals("m?") ? "m1" : command.equals("f?") ? "f1" : "t1") : arg;
                    if (floor.matches("(?i)(?:[fmt][1-7]|t[1-5])")) mc.getConnection().sendCommand("odin " + floor.toLowerCase());
                }
            }
            default -> { }
        }
    }

    private boolean enabled(String name) { ButtonSetting setting = commands.get(name); return setting != null && setting.isToggled(); }
    private boolean isPartyLeader(String channel) { return channel.equals("party") && PartyUtils.isLeader(); }
    private String resolve(String partial, String fallback) {
        String name = partial.isBlank() ? fallback : partial.trim();
        return PartyUtils.getMembers().stream().filter(member -> member.regionMatches(true, 0, name, 0, name.length())).findFirst().orElse(name);
    }
    private boolean validName(String name) { return name.trim().matches("[A-Za-z0-9_]{1,16}"); }
    private void reply(String channel, String sender, String message) {
        String command = switch (channel) {
            case "party" -> "pc "; case "guild" -> "gc "; case "coop" -> "cc "; default -> "msg " + sender + " ";
        };
        mc.getConnection().sendCommand(command + message);
    }
}
