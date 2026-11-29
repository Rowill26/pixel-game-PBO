package id.girah.proto;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;
import java.util.Map;

/**
 * Pengelola audio game (BGM, jingle, suara suasana, dan SFX) dari {@code assets/audio/}.
 *
 * <p>Struktur folder mengikuti {@code docs/daftar-audio.md}:
 * <ul>
 *   <li>{@code audio/bgm/<nama>.ogg} — musik latar (loop) dan jingle menang/kalah (sekali putar)</li>
 *   <li>{@code audio/ambience/<nama>.ogg} — suara suasana tempat (loop pelan di bawah musik)</li>
 *   <li>{@code audio/sfx/<nama>.wav} — efek suara pertarungan, UI, dan adegan cerita</li>
 * </ul>
 */
public class AudioManager implements Disposable {

    private static final float BGM_VOL = 0.22f;
    private static final float JINGLE_VOL = 0.65f;
    private static final float AMBIENCE_VOL = 0.12f;
    private static final float SFX_VOL = 1.0f;
    private static final float UI_VOL = 0.38f;

    private final Map<String, Sound> sounds = new HashMap<>();
    private Music bgm;
    private String bgmKey;
    private Music jingle;
    private Music ambience;
    private String ambienceKey;
    private boolean enabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean on) {
        if (this.enabled == on) {
            return;
        }
        this.enabled = on;
        if (bgm != null) {
            bgm.setVolume(on ? BGM_VOL : 0f);
        }
        if (jingle != null) {
            jingle.setVolume(on ? JINGLE_VOL : 0f);
        }
        if (ambience != null) {
            ambience.setVolume(on ? AMBIENCE_VOL : 0f);
        }
    }

    public void toggleEnabled() {
        setEnabled(!enabled);
    }

    /** Memutar BGM dari {@code audio/bgm/<name>.ogg} secara berulang; tidak mengulang jika sama. */
    public void playBgm(String name) {
        if (Gdx.audio == null || name == null) {
            return;
        }
        stopJingle();
        if (name.equals(bgmKey) && bgm != null) {
            if (!bgm.isPlaying()) {
                bgm.setVolume(enabled ? BGM_VOL : 0f);
                bgm.play();
            }
            return;
        }
        stopBgm();
        FileHandle fh = Gdx.files.internal("audio/bgm/" + name + ".ogg");
        if (!fh.exists()) {
            Gdx.app.log("audio", "BGM tidak ditemukan: " + fh.path());
            return;
        }
        bgm = Gdx.audio.newMusic(fh);
        bgm.setLooping(true);
        bgm.setVolume(enabled ? BGM_VOL : 0f);
        bgm.play();
        bgmKey = name;
    }

    public void stopBgm() {
        if (bgm != null) {
            bgm.stop();
            bgm.dispose();
            bgm = null;
        }
        bgmKey = null;
    }

    /** Memutar jingle satu kali dari {@code audio/bgm/<name>.ogg} dan menghentikan BGM. */
    public void playJingle(String name) {
        if (Gdx.audio == null || name == null) {
            return;
        }
        stopBgm();
        stopJingle();
        FileHandle fh = Gdx.files.internal("audio/bgm/" + name + ".ogg");
        if (!fh.exists()) {
            Gdx.app.log("audio", "Jingle tidak ditemukan: " + fh.path());
            return;
        }
        jingle = Gdx.audio.newMusic(fh);
        jingle.setLooping(false);
        jingle.setVolume(enabled ? JINGLE_VOL : 0f);
        jingle.play();
    }

    public void stopJingle() {
        if (jingle != null) {
            jingle.stop();
            jingle.dispose();
            jingle = null;
        }
    }

    /** Memutar suara suasana dari {@code audio/ambience/<name>.ogg} secara berulang. */
    public void playAmbience(String name) {
        if (Gdx.audio == null) {
            return;
        }
        if (name == null) {
            stopAmbience();
            return;
        }
        if (name.equals(ambienceKey) && ambience != null) {
            if (!ambience.isPlaying()) {
                ambience.setVolume(enabled ? AMBIENCE_VOL : 0f);
                ambience.play();
            }
            return;
        }
        stopAmbience();
        FileHandle fh = Gdx.files.internal("audio/ambience/" + name + ".ogg");
        if (!fh.exists()) {
            Gdx.app.log("audio", "Ambience tidak ditemukan: " + fh.path());
            return;
        }
        ambience = Gdx.audio.newMusic(fh);
        ambience.setLooping(true);
        ambience.setVolume(enabled ? AMBIENCE_VOL : 0f);
        ambience.play();
        ambienceKey = name;
    }

    public void stopAmbience() {
        if (ambience != null) {
            ambience.stop();
            ambience.dispose();
            ambience = null;
        }
        ambienceKey = null;
    }

    /** Memilih dan memutar ambience sesuai nama lokasi/arena di {@code assets/arena/}. */
    public void playAmbienceForArena(String arenaKey) {
        if (arenaKey == null) {
            stopAmbience();
            return;
        }
        switch (arenaKey) {
            case "hutan":
                playAmbience("hutan");
                break;
            case "pemakaman":
                playAmbience("malam");
                break;
            case "girah":
            case "girah_battle":
            case "tapak_wangi":
                playAmbience("desa");
                break;
            case "balai_daha":
                playAmbience("istana");
                break;
            default:
                stopAmbience();
                break;
        }
    }

    private static boolean isUiSfx(String name) {
        switch (name) {
            case "pindah":
            case "pilih":
            case "batal":
            case "gagal":
            case "dialog":
            case "giliran":
            case "mulai":
                return true;
            default:
                return false;
        }
    }

    /** Memutar efek suara dari {@code audio/sfx/<name>.wav} (di-cache otomatis). */
    public void playSfx(String name) {
        playSfx(name, 1f);
    }

    public void playSfx(String name, float volumeScale) {
        if (!enabled || Gdx.audio == null || name == null) {
            return;
        }
        Sound s = sounds.get(name);
        if (s == null && !sounds.containsKey(name)) {
            FileHandle fh = Gdx.files.internal("audio/sfx/" + name + ".wav");
            if (fh.exists()) {
                s = Gdx.audio.newSound(fh);
            } else {
                Gdx.app.log("audio", "SFX tidak ditemukan: " + fh.path());
            }
            sounds.put(name, s);
        }
        if (s != null) {
            float base = isUiSfx(name) ? UI_VOL : SFX_VOL;
            s.play(Math.min(1f, base * volumeScale));
        }
    }

    @Override
    public void dispose() {
        stopBgm();
        stopJingle();
        stopAmbience();
        for (Sound s : sounds.values()) {
            if (s != null) {
                s.dispose();
            }
        }
        sounds.clear();
    }
}
