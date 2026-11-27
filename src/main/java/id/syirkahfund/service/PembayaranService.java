package id.syirkahfund.service;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.DanaSosial;
import id.syirkahfund.domain.pembiayaan.Setoran;
import id.syirkahfund.repository.PembiayaanRepository;

import java.time.Clock;
import java.util.Objects;

/**
 * Tagihan bulanan (angsuran pokok + bagian bank) dan penerimaan setoran; ta'zir dialihkan ke Dana Sosial.
 * Dikerjakan di TOLERAN-41.
 */
public class PembayaranService {

    private final PembiayaanRepository pembiayaanRepo;
    private final AuthService auth;
    private final DanaSosial danaSosial;
    private final Clock clock;

    public PembayaranService(PembiayaanRepository pembiayaanRepo, AuthService auth, DanaSosial danaSosial,
                             Clock clock) {
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.danaSosial = Objects.requireNonNull(danaSosial, "danaSosial");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public Money tagihanBerikutnya(String idPembiayaan) {
        throw new UnsupportedOperationException("TODO TOLERAN-41");
    }

    public void bayar(String idPembiayaan, Setoran s) {
        throw new UnsupportedOperationException("TODO TOLERAN-41");
    }
}
