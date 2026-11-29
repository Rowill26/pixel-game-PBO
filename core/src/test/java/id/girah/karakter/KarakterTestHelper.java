package id.girah.karakter;

/**
 * Helper khusus pengujian lintas paket (hanya ada di {@code src/test/java}).
 * Mengizinkan test di paket {@code ai}, {@code battle}, {@code io}, dan {@code pusaka}
 * menyiapkan skenario karakter terluka/gugur tanpa membuka {@link KarakterMitos#terimaSerangan}
 * sebagai {@code public} di kode produksi.
 */
public final class KarakterTestHelper {

    private KarakterTestHelper() {
    }

    public static int lukai(KarakterMitos target, int kekuatanSerangan) {
        return target.terimaSerangan(kekuatanSerangan);
    }
}
