package id.girah.io;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.SerializationException;
import id.girah.battle.StatusBattle;
import id.girah.cerita.NilaiCerita;
import id.girah.cerita.PenandaCerita;
import id.girah.cerita.StatusCerita;
import id.girah.pusaka.KembangKantil;
import id.girah.pusaka.Pusaka;
import id.girah.pusaka.TasPusaka;
import id.girah.pusaka.TirtaSuci;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Objects;

/**
 * Menyimpan dan memuat progres permainan (save/load lokal) dalam format JSON.
 *
 * <p>Data yang disimpan: posisi terakhir (id naskah cerita atau id pertarungan),
 * {@link StatusCerita} (nilai kepercayaan, penanda keputusan, dan hasil ritual Babak 5),
 * serta isi {@link TasPusaka}. Di LibGDX:
 * {@code new PenyimpanProgres(Gdx.files.local("save/progres.json").file().toPath())}.
 */
public class PenyimpanProgres {

    private static final int VERSI = 1;
    private static final String KUNCI_TIRTA_SUCI = "tirta_suci";
    private static final String KUNCI_KEMBANG_KANTIL = "kembang_kantil";

    public enum JenisPosisi {
        CERITA("cerita"),
        PERTARUNGAN("pertarungan");

        private final String kunciJson;

        JenisPosisi(String kunciJson) {
            this.kunciJson = kunciJson;
        }

        public String getKunciJson() {
            return kunciJson;
        }

        static JenisPosisi dariKunci(String kunci) {
            for (JenisPosisi j : values()) {
                if (j.kunciJson.equals(kunci)) {
                    return j;
                }
            }
            return null;
        }
    }

    /** Potret lengkap progres yang disimpan/dimuat. */
    public static final class Progres {
        private final JenisPosisi jenis;
        private final String tujuan;
        private final StatusCerita status;
        private final TasPusaka tas;

        public Progres(JenisPosisi jenis, String tujuan, StatusCerita status, TasPusaka tas) {
            this.jenis = Objects.requireNonNull(jenis, "Jenis posisi tidak boleh null");
            if (tujuan == null || tujuan.isBlank()) {
                throw new IllegalArgumentException("Tujuan progres tidak boleh kosong");
            }
            this.tujuan = tujuan;
            this.status = Objects.requireNonNull(status, "Status cerita tidak boleh null");
            this.tas = Objects.requireNonNull(tas, "Tas pusaka tidak boleh null");
        }

        public JenisPosisi getJenis() {
            return jenis;
        }

        public String getTujuan() {
            return tujuan;
        }

        public StatusCerita getStatus() {
            return status;
        }

        public TasPusaka getTas() {
            return tas;
        }
    }

    private final Path file;

    public PenyimpanProgres(Path file) {
        this.file = Objects.requireNonNull(file, "Path file simpanan tidak boleh null");
    }

    /** {@code true} jika file simpanan sudah ada di disk. */
    public boolean adaSimpanan() {
        return Files.isRegularFile(file);
    }

    /** Menyimpan progres ke file JSON secara atomik (membuat folder induk bila belum ada). */
    public void simpan(Progres progres) throws IOException {
        Objects.requireNonNull(progres, "Progres tidak boleh null");
        Path induk = file.getParent();
        if (induk != null) {
            Files.createDirectories(induk);
        }
        Path sementara = file.resolveSibling(file.getFileName().toString() + ".tmp");
        try {
            Files.writeString(sementara, keJson(progres), StandardCharsets.UTF_8);
            try {
                Files.move(sementara, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(sementara, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            Files.deleteIfExists(sementara);
            throw e;
        }
    }

    /**
     * Memuat progres dari file JSON.
     *
     * @throws IOException jika file tidak ditemukan, tidak bisa dibaca, atau isinya rusak
     */
    public Progres muat() throws IOException {
        if (!adaSimpanan()) {
            throw new IOException("File simpanan tidak ditemukan: " + file);
        }
        String mentah = Files.readString(file, StandardCharsets.UTF_8);
        return dariJson(mentah);
    }

    /** Menghapus file simpanan bila ada (mis. setelah permainan tamat). */
    public void hapus() throws IOException {
        Files.deleteIfExists(file);
    }

    private static String keJson(Progres p) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"versi\": ").append(VERSI).append(",\n");
        sb.append("  \"jenis\": \"").append(p.getJenis().getKunciJson()).append("\",\n");
        sb.append("  \"tujuan\": \"").append(escapeJson(p.getTujuan())).append("\",\n");

        sb.append("  \"nilai\": {");
        boolean pertama = true;
        for (Map.Entry<NilaiCerita, Integer> e : p.getStatus().getSemuaNilai().entrySet()) {
            if (!pertama) {
                sb.append(',');
            }
            sb.append("\n    \"").append(e.getKey().getKunciJson()).append("\": ").append(e.getValue());
            pertama = false;
        }
        sb.append(pertama ? "},\n" : "\n  },\n");

        sb.append("  \"penanda\": [");
        pertama = true;
        for (PenandaCerita penanda : p.getStatus().getSemuaPenanda()) {
            if (!pertama) {
                sb.append(',');
            }
            sb.append("\n    \"").append(penanda.getKunciJson()).append("\"");
            pertama = false;
        }
        sb.append(pertama ? "],\n" : "\n  ],\n");

        sb.append("  \"ritualDihentikanTepatWaktu\": ");
        if (!p.getStatus().isHasilRitualDiketahui()) {
            sb.append("null");
        } else {
            sb.append(p.getStatus().isRitualDihentikanTepatWaktu());
        }
        sb.append(",\n");

        sb.append("  \"pusaka\": {");
        pertama = true;
        for (Pusaka item : p.getTas().getDaftarPusaka()) {
            String kunci = kunciPusaka(item);
            if (kunci == null) {
                continue;
            }
            if (!pertama) {
                sb.append(',');
            }
            sb.append("\n    \"").append(kunci).append("\": ").append(p.getTas().jumlah(item));
            pertama = false;
        }
        sb.append(pertama ? "}\n" : "\n  }\n");
        sb.append("}\n");
        return sb.toString();
    }

    private static Progres dariJson(String mentah) throws IOException {
        JsonValue akar;
        try {
            akar = new JsonReader().parse(mentah);
        } catch (SerializationException e) {
            throw new IOException("Format JSON simpanan rusak: " + e.getMessage(), e);
        }
        if (akar == null || !akar.isObject()) {
            throw new IOException("Isi simpanan bukan objek JSON");
        }

        JsonValue versiVal = akar.get("versi");
        if (versiVal != null && !versiVal.isNull()) {
            if (!versiVal.isLong() || versiVal.asLong() != VERSI) {
                throw new IOException("Versi simpanan tidak didukung: " + versiVal);
            }
        }

        String kunciJenis = bacaTeksOpsional(akar, "jenis");
        JenisPosisi jenis = JenisPosisi.dariKunci(kunciJenis);
        if (jenis == null) {
            throw new IOException("Jenis posisi simpanan tidak valid: " + kunciJenis);
        }

        String tujuan = bacaTeksOpsional(akar, "tujuan");
        if (tujuan == null || tujuan.isBlank()) {
            throw new IOException("Tujuan simpanan kosong");
        }

        StatusCerita status = new StatusCerita();
        JsonValue nilaiObj = akar.get("nilai");
        if (nilaiObj != null) {
            if (!nilaiObj.isObject()) {
                throw new IOException("Bagian 'nilai' harus berupa objek JSON");
            }
            for (JsonValue entri = nilaiObj.child; entri != null; entri = entri.next) {
                NilaiCerita n = NilaiCerita.dariKunci(entri.name);
                if (n == null) {
                    throw new IOException("Kunci nilai cerita tidak dikenal: " + entri.name);
                }
                status.tambahNilai(n, bacaBilanganBulat(entri, "nilai." + entri.name));
            }
        }

        JsonValue penandaArr = akar.get("penanda");
        if (penandaArr != null) {
            if (!penandaArr.isArray()) {
                throw new IOException("Bagian 'penanda' harus berupa array JSON");
            }
            for (JsonValue item = penandaArr.child; item != null; item = item.next) {
                if (!item.isString()) {
                    throw new IOException("Elemen 'penanda' harus berupa string");
                }
                PenandaCerita p = PenandaCerita.dariKunci(item.asString());
                if (p == null) {
                    throw new IOException("Penanda cerita tidak dikenal: " + item.asString());
                }
                status.tandai(p);
            }
        }

        JsonValue ritual = akar.get("ritualDihentikanTepatWaktu");
        if (ritual != null && !ritual.isNull()) {
            if (!ritual.isBoolean()) {
                throw new IOException("Bagian 'ritualDihentikanTepatWaktu' harus boolean atau null");
            }
            status.catatHasilRitual(ritual.asBoolean() ? StatusBattle.MENANG : StatusBattle.WAKTU_HABIS);
        }

        TasPusaka tas = new TasPusaka();
        JsonValue pusakaObj = akar.get("pusaka");
        if (pusakaObj != null) {
            if (!pusakaObj.isObject()) {
                throw new IOException("Bagian 'pusaka' harus berupa objek JSON");
            }
            for (JsonValue entri = pusakaObj.child; entri != null; entri = entri.next) {
                Pusaka pusaka = buatPusaka(entri.name);
                if (pusaka == null) {
                    throw new IOException("Kunci pusaka tidak dikenal: " + entri.name);
                }
                int jumlah = bacaBilanganBulat(entri, "pusaka." + entri.name);
                if (jumlah < 0) {
                    throw new IOException("Jumlah pusaka tidak boleh negatif: " + entri.name);
                }
                if (jumlah > 0) {
                    tas.tambah(pusaka, jumlah);
                }
            }
        }

        return new Progres(jenis, tujuan, status, tas);
    }

    private static String bacaTeksOpsional(JsonValue akar, String kunci) throws IOException {
        JsonValue v = akar.get(kunci);
        if (v == null || v.isNull()) {
            return null;
        }
        if (!v.isString()) {
            throw new IOException("Bagian '" + kunci + "' harus berupa string");
        }
        return v.asString();
    }

    private static int bacaBilanganBulat(JsonValue v, String letak) throws IOException {
        if (!v.isLong()) {
            throw new IOException("Bagian '" + letak + "' harus berupa bilangan bulat");
        }
        long nilai = v.asLong();
        if (nilai < Integer.MIN_VALUE || nilai > Integer.MAX_VALUE) {
            throw new IOException("Bagian '" + letak + "' di luar rentang integer: " + nilai);
        }
        return (int) nilai;
    }

    private static String kunciPusaka(Pusaka p) {
        if (p instanceof TirtaSuci) {
            return KUNCI_TIRTA_SUCI;
        }
        if (p instanceof KembangKantil) {
            return KUNCI_KEMBANG_KANTIL;
        }
        return null;
    }

    private static Pusaka buatPusaka(String kunci) {
        if (KUNCI_TIRTA_SUCI.equals(kunci)) {
            return new TirtaSuci();
        }
        if (KUNCI_KEMBANG_KANTIL.equals(kunci)) {
            return new KembangKantil();
        }
        return null;
    }

    private static String escapeJson(String teks) {
        return teks.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
