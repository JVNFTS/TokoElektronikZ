package com.PBO2.Tokoelektronikzeus.controller;

import com.PBO2.Tokoelektronikzeus.model.*;
import com.PBO2.Tokoelektronikzeus.model.Penjualan.JenisTransaksi;
import com.PBO2.Tokoelektronikzeus.service.*;
import com.PBO2.Tokoelektronikzeus.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/transaksi")
public class TransaksiController {

    private final TransaksiService transaksiService;
    private final CustomerService customerService;
    private final BarangService barangService;
    private final UserRepository userRepository;

    public TransaksiController(TransaksiService transaksiService,
                               CustomerService customerService,
                               BarangService barangService,
                               UserRepository userRepository) {
        this.transaksiService = transaksiService;
        this.customerService = customerService;
        this.barangService = barangService;
        this.userRepository = userRepository;
    }

    private boolean belumLogin(HttpSession session) {
        return session.getAttribute("loggedInUser") == null;
    }

    @GetMapping
    public String index(HttpSession session, Model model,
                        @RequestParam(required = false) String jenis) {
        if (belumLogin(session)) return "redirect:/";

        List<Penjualan> list;
        if ("JUAL".equals(jenis)) {
            list = transaksiService.getByJenis(JenisTransaksi.JUAL);
        } else if ("BELI".equals(jenis)) {
            list = transaksiService.getByJenis(JenisTransaksi.BELI);
        } else {
            list = transaksiService.getAll();
        }

        model.addAttribute("listTransaksi", list);
        model.addAttribute("filterJenis", jenis);
        return "transaksi/index";
    }

    @GetMapping("/baru")
    public String formBaru(HttpSession session, Model model,
                           @RequestParam(defaultValue = "JUAL") String jenis) {
        if (belumLogin(session)) return "redirect:/";

        JenisTransaksi jenisEnum = JenisTransaksi.valueOf(jenis.toUpperCase());
        String noTransaksi = transaksiService.generateNoTransaksi(jenisEnum);

        model.addAttribute("noTransaksi", noTransaksi);
        model.addAttribute("jenisTransaksi", jenis.toUpperCase());
        model.addAttribute("listBarang", barangService.getAllBarang());
        model.addAttribute("listCustomer", customerService.getAllCustomer());
        return "transaksi/form";
    }

    @PostMapping("/simpan")
    public String simpan(
            @RequestParam String noTransaksi,
            @RequestParam String jenisTransaksi,
            @RequestParam(required = false) Long customerId,
            @RequestParam String keterangan,
            @RequestParam List<String> kodeBarang,
            @RequestParam List<Integer> jumlah,
            HttpSession session,
            RedirectAttributes ra) {

        if (belumLogin(session)) return "redirect:/";

        try {
            String usernameLogin = (String) session.getAttribute("loggedInUser");
            User user = userRepository.findByUsername(usernameLogin)
                    .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

            Penjualan penjualan = new Penjualan();
            penjualan.setNoTransaksi(noTransaksi);
            penjualan.setJenisTransaksi(JenisTransaksi.valueOf(jenisTransaksi));
            penjualan.setUser(user);
            penjualan.setKeterangan(keterangan);

            if (customerId != null) {
                Customer customer = customerService.getById(customerId);
                penjualan.setCustomer(customer);
            }

            List<PenjualanDetail> details = new ArrayList<>();
            for (int i = 0; i < kodeBarang.size(); i++) {
                Barang barang = new Barang();
                barang.setKodeBarang(kodeBarang.get(i));

                PenjualanDetail detail = new PenjualanDetail();
                detail.setBarang(barang);
                detail.setJumlah(jumlah.get(i));
                details.add(detail);
            }

            transaksiService.simpanTransaksi(penjualan, details);
            ra.addFlashAttribute("sukses", "Transaksi " + noTransaksi + " berhasil disimpan.");

        } catch (Exception e) {
            ra.addFlashAttribute("error", "Gagal: " + e.getMessage());
            return "redirect:/transaksi/baru?jenis=" + jenisTransaksi;
        }

        return "redirect:/transaksi";
    }

    @GetMapping("/detail/{noTransaksi}")
    public String detail(@PathVariable String noTransaksi,
                         HttpSession session, Model model) {
        if (belumLogin(session)) return "redirect:/";

        Penjualan penjualan = transaksiService.getByNo(noTransaksi);
        List<PenjualanDetail> details = transaksiService.getDetailByNo(noTransaksi);

        model.addAttribute("penjualan", penjualan);
        model.addAttribute("details", details);
        return "transaksi/detail";
    }
}