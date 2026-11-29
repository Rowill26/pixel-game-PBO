package id.girah.karakter;

/**
 * Daftar efek pemulihan resmi di luar jurus karakter (pusaka dan bantuan sekutu).
 *
 * <p>Dipakai oleh {@link KarakterMitos#terimaPemulihan(EfekPemulihan)} agar paket luar
 * tidak bisa mengubah nyawa atau energi batin dengan angka sembarangan, sementara
 * {@link KarakterMitos#sembuhkan(int)} dan {@link KarakterMitos#pulihkanEnergiBatin(int)}
 * tetap bersifat {@code protected}.
 */
public enum EfekPemulihan {
    /** Air suci dari {@code TirtaSuci}: memulihkan 50 nyawa. */
    TIRTA_SUCI(50, 0),
    /** Bunga dari {@code KembangKantil}: memulihkan 30 energi batin. */
    KEMBANG_KANTIL(0, 30),
    /** Bantuan Ratna Manggali di Babak 5: memulihkan 15 nyawa. */
    DOA_RATNA(15, 0),
    /** Bantuan Mpu Bharadah di Babak 5: memulihkan 10 energi batin. */
    LINGKAR_BHARADAH(0, 10);

    private final int pulihNyawa;
    private final int pulihEnergi;

    EfekPemulihan(int pulihNyawa, int pulihEnergi) {
        this.pulihNyawa = pulihNyawa;
        this.pulihEnergi = pulihEnergi;
    }

    public int getPulihNyawa() {
        return pulihNyawa;
    }

    public int getPulihEnergi() {
        return pulihEnergi;
    }
}
