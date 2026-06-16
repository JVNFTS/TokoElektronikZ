package com.PBO2.Tokoelektronikzeus.service;

import com.PBO2.Tokoelektronikzeus.model.*;
import com.PBO2.Tokoelektronikzeus.model.Penjualan.JenisTransaksi;
import com.PBO2.Tokoelektronikzeus.model.StokLog.JenisMutasi;
import com.PBO2.Tokoelektronikzeus.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TransaksiService {

    private final PenjualanRepository penjualanRepository;
    private final PenjualanDetailRepository detailRepository;
    private final BarangRepository barangRepository;
    private final StokLogRepository stokLogRepository;
    private final UserRepository userRepository;

    public TransaksiService(PenjualanRepository penjualanRepository, PenjualanDetailRepository detailRepository, BarangRepository barangRepository, StokLogRepository stokLogRepository, UserRepository userRepository) {
        this.penjualanRepository = penjualanRepository;
        this.detailRepository = detailRepository;
        this.barangRepository = barangRepository;
        this.stokLogRepository = stokLogRepository;
        this.userRepository = userRepository;
    }

    public String generateNoTransaksi(JenisTransaksi jenis) {
        String prefix = jenis == JenisTransaksi.JUAL ? "JL" : "BL";
        String tanggal = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        List<Penjualan> all = penjualanRepository.findAllOrderByNoTransaksiDesc();

        int urutan = 1;
        String prefixFull = prefix + tanggal;
        for (Penjualan p : all) {
            if (p.getNoTransaksi().startsWith(prefixFull)) {
                urutan = Integer.parseInt(p.getNoTransaksi().substring(prefixFull.length())) + 1;
                break;
            }
        }
        return String.format("%s%03d", prefixFull, urutan);
    }

    @Transactional
    public void simpanTransaksi(Penjualan penjualan, List<PenjualanDetail> details) {
        double total = 0;

        for (PenjualanDetail detail : details) {
            Barang barang = barangRepository.findById(detail.getBarang().getKodeBarang())
                    .orElseThrow(() -> new RuntimeException("Barang tidak ditemukan: "
                            + detail.getBarang().getKodeBarang()));

            int stokSebelum = barang.getStok();
            int jumlah = detail.getJumlah();

            if (penjualan.getJenisTransaksi() == JenisTransaksi.JUAL) {
                if (barang.getStok() < jumlah) {
                    throw new RuntimeException("Stok tidak cukup untuk: " + barang.getNamaBarang());
                }
                barang.setStok(stokSebelum - jumlah);
            } else {
                barang.setStok(stokSebelum + jumlah);
            }

            barangRepository.save(barang);

            JenisMutasi mutasi = penjualan.getJenisTransaksi() == JenisTransaksi.JUAL
                    ? JenisMutasi.KELUAR : JenisMutasi.MASUK;

            stokLogRepository.save(new StokLog(
                    barang, mutasi, jumlah, stokSebelum, barang.getStok(),
                    penjualan.getNoTransaksi(), penjualan.getJenisTransaksi().name()));

            detail.setPenjualan(penjualan);
            detail.setHargaSatuan(barang.getHarga());
            detail.setSubtotal(jumlah * barang.getHarga());
            total += detail.getSubtotal();
        }

        penjualan.setTotalHarga(total);
        penjualan.setTanggalTransaksi(LocalDateTime.now());
        penjualanRepository.save(penjualan);
        detailRepository.saveAll(details);
    }

    public List<Penjualan> getAll() {
        return penjualanRepository.findAll();
    }

    public List<Penjualan> getByJenis(JenisTransaksi jenis) {
        return penjualanRepository.findByJenisTransaksi(jenis);
    }

    public Penjualan getByNo(String noTransaksi) {
        return penjualanRepository.findById(noTransaksi).orElse(null);
    }

    public List<Penjualan> getByPeriode(LocalDateTime dari, LocalDateTime sampai) {
        return penjualanRepository.findByTanggalTransaksiBetween(dari, sampai);
    }

    public List<PenjualanDetail> getDetailByNo(String noTransaksi) {
        return detailRepository.findByPenjualan_NoTransaksi(noTransaksi);
    }
}