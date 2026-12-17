package xyz.revampes.Revamp.utility.skyblock;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import xyz.revampes.Revamp.Revampes;
import xyz.revampes.Revamp.events.impl.ReceiveMessageEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tracks the local player's Hypixel party from the server's party messages. */
public final class PartyUtils {
    private static final Minecraft mc = Minecraft.getInstance();
    private static final PartyUtils INSTANCE = new PartyUtils();

    private static final Pattern JOINED_SELF = Pattern.compile("^You have joined (?:(?:\\[[^]]*]) ?)?(\\w{1,16})'s? party!$");
    private static final Pattern JOINED_OTHER = Pattern.compile("^(?:\\[[^]]*])? ?(\\w{1,16}) joined the party\\.$");
    private static final Pattern LEFT = Pattern.compile("^(?:\\[[^]]*])? ?(\\w{1,16}) has left the party\\.$");
    private static final Pattern KICKED = Pattern.compile("^(?:\\[[^]]*])? ?(\\w{1,16}) has been removed from the party\\.$");
    private static final Pattern KICKED_OFFLINE = Pattern.compile("^Kicked (?:\\[[^]]*])? ?(\\w{1,16}) because they were offline\\.$");
    private static final Pattern DISCONNECTED = Pattern.compile("^(?:\\[[^]]*])? ?(\\w{1,16}) was removed from your party because they disconnected\\.$");
    private static final Pattern TRANSFER = Pattern.compile("^The party was transferred to (?:\\[[^]]*])? ?(\\w{1,16}) by (?:\\[[^]]*])? ?(\\w{1,16})$");
    private static final Pattern TRANSFER_LEFT = Pattern.compile("^The party was transferred to (?:\\[[^]]*])? ?(\\w{1,16}) because (?:\\[[^]]*])? ?(\\w{1,16}) left$");
    private static final Pattern LEADER_DISCONNECTED = Pattern.compile("^The party leader, (?:\\[[^]]*])? ?(\\w{1,16}) has disconnected, they have 5 minutes to rejoin before the party is disbanded\\.$");
    private static final Pattern LEADER_REJOINED = Pattern.compile("^The party leader (?:\\[[^]]*])? ?(\\w{1,16}) has rejoined\\.$");
    private static final Pattern INVITE = Pattern.compile("^(?:\\[[^]]*])? ?(\\w{1,16}) invited (?:\\[[^]]*])? ?(\\w{1,16}) to the party! They have 60 seconds to accept\\.$");
    private static final Pattern PARTY_CHAT = Pattern.compile("^Party > (?:\\[[^]]*])? ?(\\w{1,16}): .+$");
    private static final Pattern MEMBERS = Pattern.compile("^Party (Leader|Moderators|Members): (.+)$");
    private static final Pattern MEMBER = Pattern.compile("^(?:\\[[^]]*])? ?(\\w{1,16})$");
    private static final Pattern PARTY_WITH = Pattern.compile("^You'll be partying with: (.+)$");

    private final List<String> members = new ArrayList<>();
    private String partyLeader;
    private boolean inParty;

    private PartyUtils() {
        Revampes.EVENT_BUS.subscribe(this);
    }

    /** Initializes the party tracker even when chat commands are disabled. */
    public static void init() { /* Class initialization creates and subscribes the singleton. */ }

    public static List<String> getMembers() { return List.copyOf(INSTANCE.members); }
    public static String getPartyLeader() { return INSTANCE.partyLeader; }
    public static boolean isInParty() { return INSTANCE.inParty; }
    public static boolean isLeader() {
        return INSTANCE.partyLeader != null && mc.player != null
                && INSTANCE.partyLeader.equalsIgnoreCase(mc.player.getName().getString());
    }
    public static boolean isMember(String name) {
        return INSTANCE.members.stream().anyMatch(member -> member.equalsIgnoreCase(name));
    }

    @EventHandler
    public void onChat(ReceiveMessageEvent event) {
        String message = event.getMessage().getString().replaceAll("§.", "").trim();
        Matcher match;

        if ((match = JOINED_SELF.matcher(message)).matches()) {
            clear();
            partyLeader = match.group(1);
            add(partyLeader);
            if (mc.player != null) add(mc.player.getName().getString());
        } else if ((match = JOINED_OTHER.matcher(message)).matches()) add(match.group(1));
        else if ((match = LEFT.matcher(message)).matches() || (match = KICKED.matcher(message)).matches()
                || (match = KICKED_OFFLINE.matcher(message)).matches() || (match = DISCONNECTED.matcher(message)).matches()) {
            remove(match.group(1));
        } else if ((match = TRANSFER.matcher(message)).matches()) {
            partyLeader = match.group(1); add(match.group(1)); add(match.group(2));
        } else if ((match = TRANSFER_LEFT.matcher(message)).matches()) {
            partyLeader = match.group(1); add(match.group(1)); remove(match.group(2));
        } else if ((match = LEADER_DISCONNECTED.matcher(message)).matches() || (match = LEADER_REJOINED.matcher(message)).matches()) {
            partyLeader = match.group(1);
        } else if ((match = PARTY_CHAT.matcher(message)).matches()) add(match.group(1));
        else if ((match = INVITE.matcher(message)).matches()) {
            add(match.group(1)); if (partyLeader == null) partyLeader = match.group(1);
        } else if ((match = MEMBERS.matcher(message)).matches()) {
            String[] names = match.group(2).split(" ●");
            for (String segment : names) {
                Matcher member = MEMBER.matcher(segment.trim());
                if (member.matches()) {
                    add(member.group(1));
                    if ("Leader".equals(match.group(1))) partyLeader = member.group(1);
                }
            }
        } else if ((match = PARTY_WITH.matcher(message)).matches()) {
            for (String name : match.group(1).split(", ")) {
                Matcher member = MEMBER.matcher(name.trim()); if (member.matches()) add(member.group(1));
            }
        } else if (message.equals("Party Finder > Your party has been queued in the dungeon finder!")) {
            if (mc.player != null) add(mc.player.getName().getString());
            if (partyLeader == null && mc.player != null) partyLeader = mc.player.getName().getString();
        } else if (message.matches("^Party Finder > \\w{1,16} joined the dungeon group! \\(\\w+ Level \\d+\\)$")) {
            Matcher finder = Pattern.compile("^Party Finder > (\\w{1,16}) joined").matcher(message); if (finder.find()) add(finder.group(1));
        } else if (message.matches("^Party Finder > (?:\\[[^]]*])? ?\\w{1,16} joined the group! \\(Combat Level \\d+\\)$")) {
            Matcher finder = Pattern.compile("^Party Finder > (?:\\[[^]]*])? ?(\\w{1,16}) joined").matcher(message); if (finder.find()) add(finder.group(1));
        } else if (message.matches("^(?:(?:\\[[^]]*])? ?\\w{1,16} has disbanded the party!|You have been kicked from the party by .+|The party was disbanded because all invites expired and the party was empty\\.|The party was disbanded because the party leader disconnected\\.|You left the party\\.|You are not currently in a party\\.)$")) {
            clear();
        }
    }

    private void add(String name) {
        inParty = true;
        if (!isMember(name)) members.add(name);
    }
    private void remove(String name) {
        members.removeIf(member -> member.equalsIgnoreCase(name));
        if (members.isEmpty()) clear();
        else if (name.equalsIgnoreCase(partyLeader)) partyLeader = null;
    }
    private void clear() { members.clear(); partyLeader = null; inParty = false; }
}
