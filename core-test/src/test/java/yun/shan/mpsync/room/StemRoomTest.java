package yun.shan.mpsync.room;

import com.google.gson.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import yun.shan.mpsync.config.MpConfig;
import yun.shan.mpsync.net.*;
import yun.shan.mpsync.support.FakePlatform;
import yun.shan.mpsync.command.MpTextCommands;

class StemRoomTest {
    FakePlatform host = new FakePlatform();
    MpConfig cfg = new MpConfig();
    UUID owner = host.addPlayer("Owner"), guest = host.addPlayer("Guest"), old = host.addPlayer("Legacy");
    RoomManager manager = new RoomManager(cfg);
    Room room;
    long now;
    @BeforeEach void init() {
        Net.bind(host);
        hello(owner);
        hello(guest);
        Net.markCapable(old);
        manager.handle(old,Proto.msg(Proto.C_HELLO));
        room=manager.create(owner,"test");
        manager.join(guest,room.code);
        manager.join(old,room.code);
        now=System.currentTimeMillis()+100;
    }
    void hello(UUID id) {
        Net.markCapable(id);
        JsonObject m=Proto.msg(Proto.C_HELLO);
        m.addProperty("stemProtocol",1);
        manager.handle(id,m);
    }
    JsonObject frame(UUID id) {
        return host.sent.stream().filter(e->e.to().equals(id)&&e.op().equals("stem_state"))
                .reduce((x,y)->y).orElseThrow().frame();
    }
    JsonObject update(int gain) {
        JsonObject m=Proto.msg("stem_set");
        m.addProperty("room",room.id);
        m.addProperty("entry",0);
        m.addProperty("track","");
        m.add("mix",StemMix.OFF.gain("vocal",gain).json());
        return m;
    }
    int vocal(UUID id) { return StemMix.parse(frame(id).getAsJsonObject("mix")).vocal(); }
    @Test void mergedUpdatesAndLegacy() {
        manager.tick();
        host.clear();
        for (int x=0;x<=30;x++) manager.handle(owner,update(x));
        room.stems.tick(Set.of(owner,guest),now+500);
        assertEquals(30,vocal(guest));
        assertEquals(2,host.count("stem_state"));
        assertFalse(host.sent.stream().anyMatch(e->e.to().equals(old)));
        assertEquals(30,vocal(owner));
    }
    @Test void lateJoinReconnectTransfer() {
        manager.stemCommand(owner,new String[]{"stem","preset","karaoke"});
        UUID late=host.addPlayer("Late");
        hello(late);
        manager.join(late,room.code);
        manager.tick();
        assertEquals(0,vocal(late));
        manager.onPlayerQuit(late);
        room.transfer(owner,guest);
        host.clear();
        manager.onPlayerJoin(late);
        hello(late);
        room.stems.tick(Set.of(owner,guest,late),now+2000);
        assertEquals(0,vocal(late));
        assertTrue(frame(guest).get("control").getAsBoolean());
    }
    @Test void rejectsUnauthorizedMalformedAndStale() {
        manager.handle(guest,update(50));
        JsonObject m=update(50);
        m.getAsJsonObject("mix").addProperty("vocal",201);
        manager.handle(owner,m);
        m.getAsJsonObject("mix").addProperty("vocal",1.5);
        manager.handle(owner,m);
        m.getAsJsonObject("mix").addProperty("vocal","0");
        manager.handle(owner,m);
        m=update(10);
        m.addProperty("entry",903);
        manager.handle(owner,m);
        manager.tick();
        assertEquals(100,vocal(owner));
        assertFalse(frame(guest).get("control").getAsBoolean());
    }
    @Test void strictGateAndFailure() {
        Track song=new Track("netease","123");
        song.durationMs=240000;
        song.adoptUrl("https://m8c.music.126.net/s.mp3",now+500000,240000,cfg);
        manager.stemCommand(owner,new String[]{"stem","policy","strict"});
        manager.stemCommand(owner,new String[]{"stem","on"});
        room.playNow(owner,"Owner",song);
        assertFalse(room.isPlaying());
        manager.tick();
        assertTrue(frame(owner).get("waiting").getAsBoolean());
        for (UUID id:List.of(owner,guest)) {
            JsonObject report=Proto.msg("stem_report");
            for (String k : List.of("room","track","entry")) report.add(k,frame(id).get(k));
            report.addProperty("capable",true);
            report.addProperty("follow",true);
            report.addProperty("progress",id.equals(owner)?100:0);
            report.addProperty("failed",id.equals(guest));
            manager.handle(id,report);
        }
        room.stems.tick(Set.of(owner,guest),now+500);
        assertFalse(frame(owner).get("waiting").getAsBoolean());
        room.stems.tick(Set.of(owner,guest),now+800);
        assertTrue(room.isPlaying());
        manager.stemCommand(owner,new String[]{"stem","off"});
        manager.stemCommand(owner,new String[]{"stem","on"});
        room.stems.tick(Set.of(owner,guest),now+100000);
        assertFalse(frame(owner).get("waiting").getAsBoolean());
    }
    @Test void channelPermissionsAndCommandBounds() {
        manager.leave(guest);
        Room ch=manager.joinChannel(guest);
        assertFalse(ch.stems.controls(guest));
        host.operators.add(guest);
        assertTrue(ch.stems.controls(guest));
        assertTrue(manager.stemCommand(guest,new String[]{"stem","bass","201"}).get(0).contains("200"));
        assertTrue(MpTextCommands.suggest(new String[]{"stem","preset","ka"},List.of()).contains("karaoke"));
        cfg.stemChannel=false;
        assertFalse(ch.stems.controls(guest));
    }
    @Test void localLockedAndAuthorizedAdmin() {
        manager.stemCommand(owner,new String[]{"stem","mode","local"});
        manager.handle(owner,update(12));
        manager.tick();
        assertEquals(100,vocal(guest));
        manager.stemCommand(owner,new String[]{"stem","mode","locked"});
        manager.handle(guest,update(11));
        room.stems.tick(Set.of(owner,guest),now+300);
        assertEquals(100,vocal(owner));
        room.setRole(owner,guest,Role.ADMIN);
        manager.handle(guest,update(31));
        room.stems.tick(Set.of(owner,guest),now+600);
        assertEquals(31,vocal(owner));
        assertEquals("locked",frame(owner).get("mode").getAsString());
    }
    @Test void negotiationCanRequireNewClients() {
        manager.leave(old);
        cfg.stemAllowLegacy=false;
        assertThrows(IllegalStateException.class,()->manager.join(old,room.code));
    }
}
