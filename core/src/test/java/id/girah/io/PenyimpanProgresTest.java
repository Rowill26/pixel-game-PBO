package id.girah.io;

import static org.junit.jupiter.api.Assertions.*;

import id.girah.battle.StatusBattle;
import id.girah.cerita.NilaiCerita;
import id.girah.cerita.PenandaCerita;
import id.girah.cerita.StatusCerita;
import id.girah.io.PenyimpanProgres.JenisPosisi;
import id.girah.io.PenyimpanProgres.Progres;
import id.girah.pusaka.KembangKantil;
import id.girah.pusaka.TasPusaka;
import id.girah.pusaka.TirtaSuci;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PenyimpanProgresTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Simpan dan muat mengembalikan posisi, StatusCerita, dan TasPusaka secara utuh")
    void simpanDanMuatUtuh() throws IOException {
        Path file = tempDir.resolve("save/progres.json");
        PenyimpanProgres penyimpan = new PenyimpanProgres(file);
        assertFalse(penyimpan.adaSimpanan());

        StatusCerita status = new StatusCerita();
        status.tambahNilai(NilaiCerita.KEPERCAYAAN_RATNA, 2);
        status.tambahNilai(NilaiCerita.WARGA_SELAMAT, 3);
        status.tandai(PenandaCerita.PENAWAR_GIRAH_DULU);
        status.tandai(PenandaCerita.BAHULA_JUJUR);
        status.catatHasilRitual(StatusBattle.MENANG);

        TasPusaka tas = new TasPusaka();
        tas.tambah(new TirtaSuci(), 2);
        tas.tambah(new KembangKantil(), 1);

        penyimpan.simpan(new Progres(JenisPosisi.CERITA, "babak5_akhir", status, tas));
        assertTrue(penyimpan.adaSimpanan());

        Progres hasil = penyimpan.muat();
        assertEquals(JenisPosisi.CERITA, hasil.getJenis());
        assertEquals("babak5_akhir", hasil.getTujuan());
        assertEquals(2, hasil.getStatus().getNilai(NilaiCerita.KEPERCAYAAN_RATNA));
        assertEquals(3, hasil.getStatus().getNilai(NilaiCerita.WARGA_SELAMAT));
        assertEquals(0, hasil.getStatus().getNilai(NilaiCerita.KEPERCAYAAN_GIRAH));
        assertTrue(hasil.getStatus().punya(PenandaCerita.PENAWAR_GIRAH_DULU));
        assertTrue(hasil.getStatus().punya(PenandaCerita.BAHULA_JUJUR));
        assertFalse(hasil.getStatus().punya(PenandaCerita.KITAB_DIAMBIL_DIAM_DIAM));
        assertTrue(hasil.getStatus().isHasilRitualDiketahui());
        assertTrue(hasil.getStatus().isRitualDihentikanTepatWaktu());
        assertEquals(2, hasil.getTas().jumlah(new TirtaSuci()));
        assertEquals(1, hasil.getTas().jumlah(new KembangKantil()));
    }

    @Test
    @DisplayName("Simpanan pertarungan dengan tas kosong dan ritual belum selesai tetap konsisten")
    void simpanPertarunganTasKosong() throws IOException {
        PenyimpanProgres penyimpan = new PenyimpanProgres(tempDir.resolve("progres.json"));
        StatusCerita status = new StatusCerita();
        TasPusaka tasKosong = new TasPusaka();

        penyimpan.simpan(new Progres(JenisPosisi.PERTARUNGAN, "babak1_hutan", status, tasKosong));
        Progres hasil = penyimpan.muat();

        assertEquals(JenisPosisi.PERTARUNGAN, hasil.getJenis());
        assertEquals("babak1_hutan", hasil.getTujuan());
        assertFalse(hasil.getStatus().isHasilRitualDiketahui());
        assertTrue(hasil.getTas().isKosong());
    }

    @Test
    void hapusMenghilangkanSimpanan() throws IOException {
        PenyimpanProgres penyimpan = new PenyimpanProgres(tempDir.resolve("progres.json"));
        penyimpan.simpan(new Progres(JenisPosisi.CERITA, "babak1_pembuka", new StatusCerita(), new TasPusaka()));
        assertTrue(penyimpan.adaSimpanan());

        penyimpan.hapus();
        assertFalse(penyimpan.adaSimpanan());
    }

    @Test
    void fileRusakMelemparIOException() throws IOException {
        Path file = tempDir.resolve("rusak.json");
        Files.writeString(file, "{ bukan json valid", StandardCharsets.UTF_8);
        PenyimpanProgres penyimpan = new PenyimpanProgres(file);

        assertThrows(IOException.class, penyimpan::muat);
    }

    @Test
    @DisplayName("Tipe nilai JSON salah di nilai/penanda/pusaka melempar IOException, bukan unchecked exception")
    void tipeJsonSalahMelemparIOException() throws IOException {
        Path fileNilai = tempDir.resolve("nilai_salah.json");
        Files.writeString(fileNilai,
                "{\"versi\":1,\"jenis\":\"cerita\",\"tujuan\":\"babak1\",\"nilai\":{\"kepercayaanRatna\":\"bukan_angka\"}}",
                StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> new PenyimpanProgres(fileNilai).muat());

        Path filePenanda = tempDir.resolve("penanda_salah.json");
        Files.writeString(filePenanda,
                "{\"versi\":1,\"jenis\":\"cerita\",\"tujuan\":\"babak1\",\"penanda\":[123]}",
                StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> new PenyimpanProgres(filePenanda).muat());

        Path filePusaka = tempDir.resolve("pusaka_salah.json");
        Files.writeString(filePusaka,
                "{\"versi\":1,\"jenis\":\"cerita\",\"tujuan\":\"babak1\",\"pusaka\":{\"tirta_suci\":\"dua\"}}",
                StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> new PenyimpanProgres(filePusaka).muat());

        Path fileVersi = tempDir.resolve("versi_salah.json");
        Files.writeString(fileVersi,
                "{\"versi\":99,\"jenis\":\"cerita\",\"tujuan\":\"babak1\"}",
                StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> new PenyimpanProgres(fileVersi).muat());
    }

    @Test
    @DisplayName("Simpan atomik tidak menyisakan file .tmp")
    void simpanTidakMenyisakanTmp() throws IOException {
        Path file = tempDir.resolve("progres.json");
        PenyimpanProgres penyimpan = new PenyimpanProgres(file);
        penyimpan.simpan(new Progres(JenisPosisi.CERITA, "babak1_balai_daha", new StatusCerita(), new TasPusaka()));

        assertTrue(Files.exists(file));
        assertFalse(Files.exists(tempDir.resolve("progres.json.tmp")));
    }
}
